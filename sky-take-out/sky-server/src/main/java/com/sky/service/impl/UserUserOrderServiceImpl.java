package com.sky.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.annotation.PreventDuplicate;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.AddressBookService;
import com.sky.service.CouponService;
import com.sky.service.UserOrderService;
import com.sky.service.ShoppingCartService;
import com.sky.utils.UserInfoUtil;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.CouponUseVO;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserUserOrderServiceImpl implements UserOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private AddressBookService addressBookService;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WeChatPayUtil weChatPayUtil;

    @Autowired
    private WebSocketServer webSocketServer;

    @Autowired
    private CouponService couponService;

    private static final BigDecimal packAmount = BigDecimal.ONE;

    private static final BigDecimal delivery_cost = BigDecimal.valueOf(6);

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @Transactional
    @PreventDuplicate(prefix = "order:submit")
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {
        //设置用户id
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();

        //校验地址是否是当前用户的地址
        AddressBook addr = addressBookService.getOwnedAddressOrThrow(ordersSubmitDTO.getAddressBookId());

        //查询购物车，获取订单中的商品
        List<ShoppingCart> shoppingCarts = shoppingCartMapper.listByUserId(userId);
        if (shoppingCarts == null || shoppingCarts.isEmpty()) {
            throw new OrderBusinessException("购物车为空");
        }

        //商品总额（不含打包费/配送费）
        BigDecimal goodsAmount = BigDecimal.ZERO;
        //商品数量
        int cnt = 0;
        //计算金额
        for (ShoppingCart cart : shoppingCarts) {
            //商品单价
            BigDecimal unitPrice = cart.getAmount();
            //商品数量
            Integer number = cart.getNumber();
            goodsAmount = goodsAmount.add(unitPrice.multiply(BigDecimal.valueOf(number)), MathContext.DECIMAL128);
            cnt += cart.getNumber();
        }

        //优惠券计算与校验（优惠基于商品总额）
        List<Long> couponIdList = parseCouponIds(ordersSubmitDTO.getCouponIds());
        List<CouponUseVO> couponUseList = couponService.calculateDiscount(couponIdList, userId, goodsAmount);
        BigDecimal couponAmount = couponUseList.stream()
                .map(CouponUseVO::getDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (couponAmount.compareTo(goodsAmount) > 0) {
            couponAmount = goodsAmount;
        }

        //总打包费
        BigDecimal totalPackAmount = packAmount.multiply(BigDecimal.valueOf(cnt));
        //实付金额 = 商品总额 + 配送费 + 打包费 - 优惠
        BigDecimal amount = goodsAmount.add(delivery_cost).add(totalPackAmount).subtract(couponAmount);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            amount = BigDecimal.ZERO;
        }

        //赋值
        Orders order = new Orders();
        //ordersSubmitDTO属性拷贝给order
        BeanUtils.copyProperties(ordersSubmitDTO, order);
        //设置金额
        order.setAmount(amount);
        //优惠券金额与核销快照
        order.setCouponAmount(couponAmount);
        if (!couponUseList.isEmpty()) {
            order.setCouponIds(ordersSubmitDTO.getCouponIds());
            order.setCouponSnapshots(JSON.toJSONString(couponUseList));
        }
        //用户id
        order.setUserId(userId);
        //用户下单 进入付款页面 所以设置为待付款
        order.setStatus(Orders.PENDING_PAYMENT);
        //支付状态为未支付
        order.setPayStatus(Orders.UN_PAID);
        //addr属性拷贝给order
        BeanUtils.copyProperties(addr, order);
        //防止将addr的id赋给order
        order.setId(null);
        //设置地址
        order.setAddress(addr.getDetail());
        //设置时间
        order.setOrderTime(LocalDateTime.now());
        //设置订单 雪花算法
        order.setNumber(IdUtil.getSnowflakeNextIdStr());
        //插入数据
        orderMapper.insert(order);

        Long orderId = order.getId();
        if (orderId == null) {
            throw new OrderBusinessException("订单插入数据库失败");
        }

        //填充orderDetailList
        List<OrderDetail> orderDetailList = new ArrayList<>(shoppingCarts.size());
        for (ShoppingCart cart : shoppingCarts) {
            //给orderDetail赋值
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            //防止cart的id赋给orderDetail
            orderDetail.setId(null);
            orderDetail.setOrderId(orderId);
            //插入
            orderDetailList.add(orderDetail);
        }
        orderDetailMapper.insertBatch(orderDetailList);

        OrderSubmitVO res = OrderSubmitVO.builder()
                .id(orderId)
                .orderNumber(order.getNumber())
                .orderAmount(order.getAmount())
                .orderTime(order.getOrderTime()).build();

        //下单完毕后清空购物车
        shoppingCartMapper.deleteByUserId(userId);
        return res;
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();

//        //调用微信支付接口，生成预支付交易单
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //商户订单号
//                new BigDecimal(0.01), //支付金额，单位 元
//                "苍穹外卖订单", //商品描述
//                user.getOpenid() //微信用户的openid
//        );
//
//        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
//            throw new OrderBusinessException("该订单已支付");
//        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "ORDERPAID");
        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        //获取订单号码
        String orderNumber = ordersPaymentDTO.getOrderNumber();
        Orders order = orderMapper.getByNumber(orderNumber);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }
        //幂等：非待付款订单直接返回，避免重复置状态/重复核销优惠券
        if (!Orders.PENDING_PAYMENT.equals(order.getStatus())) {
            return vo;
        }

        //为替代微信支付成功后的数据库订单状态更新，多定义一个方法进行修改
        Integer OrderPaidStatus = Orders.PAID; //支付状态，已支付
        Integer OrderStatus = Orders.TO_BE_CONFIRMED; //订单状态，待接单
        //发现没有将支付时间 check_out 属性赋值，所以在这里更新
        LocalDateTime check_out_time = LocalDateTime.now();

        log.info("调用updateStatus，用于替换微信支付更新数据库状态的问题");
        orderMapper.updateStatus(OrderStatus, OrderPaidStatus, check_out_time, orderNumber);

        //支付成功核销优惠券
        couponService.useCoupons(parseCouponIds(order.getCouponIds()), order.getUserId(), order.getId());

        Map map = new HashMap();
        map.put("type", 1); // 1表示来单提醒 2表示客户催单
        map.put("orderId", order.getId());
        map.put("content", "订单号：" + orderNumber);

        String jsonStr = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonStr);

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);
        if (ordersDB == null) {
            throw new OrderBusinessException("订单不存在");
        }
        //幂等：非待付款订单直接返回，避免重复核销优惠券
        if (!Orders.PENDING_PAYMENT.equals(ordersDB.getStatus())) {
            return;
        }

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);

        //支付成功核销优惠券
        couponService.useCoupons(parseCouponIds(ordersDB.getCouponIds()), ordersDB.getUserId(), ordersDB.getId());
    }

    /**
     * 分页查询历史订单
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    public PageResult page(Integer page, Integer pageSize, Integer status) {
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();

        PageHelper.startPage(page, pageSize);

        //根据用户id和订单状态获取订单记录（包含评价信息）
        List<OrderVO> orderVOs = orderMapper.getOrderVOByUserIdAndStatus(userId, status);
        if (orderVOs == null || orderVOs.isEmpty()) {
            return new PageResult(0L, new ArrayList<OrderVO>());
        }

        //获取订单明细
        List<OrderDetail> orderDetails = orderDetailMapper.getByOrderVOs(orderVOs);
        if (orderDetails == null || orderDetails.isEmpty()) {
            log.warn("用户 userId={} 存在订单但无任何明细，订单ID列表：{}", userId,
                    orderVOs.stream().map(OrderVO::getId).collect(Collectors.toList()));
        }

        //组装orderVO，填充订单明细
        List<OrderVO> res = new ArrayList<>();
        for (OrderVO orderVO : orderVOs) {
            res.add(fillOrderVOWithDetails(orderDetails, orderVO));
        }
        return new PageResult(new PageInfo<>(orderVOs).getTotal(), res);
    }

    /**
     * 查询订单详情（仅限订单所属用户）
     * @param orderId 订单ID
     * @return 订单详情VO（明细列表可能为空）
     * @throws OrderBusinessException 订单不存在或不属于当前用户
     */
    public OrderVO orderDetail(Long orderId) {
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();

        OrderVO orderVO = orderMapper.selectOrderDetailById(orderId);
        if (orderVO == null) {
            throw new OrderBusinessException("订单不存在，orderId=" + orderId);
        }
        if (!Objects.equals(orderVO.getUserId(), userId)) {
            throw new OrderBusinessException("订单不属于当前用户");
        }

        //获取订单明细
        List<OrderDetail> orderDetails = orderVO.getOrderDetailList();
        if (orderDetails == null || orderDetails.isEmpty()) {
            log.warn("用户 userId = {} 存在订单但无任何明细，订单ID = {}", userId, orderId);
        }
        return orderVO;
    }

    /**
     * 取消订单
     * @param orderId
     */
    public void cancelOrder(Long orderId) {
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        Orders order = orderMapper.getById(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在 orderId = " + orderId);
        }

        //校验订单是否属于当前用户
        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException("订单不属于当前用户 orderId = " + orderId);
        }

        //订单已取消，直接返回成功
        if (order.getStatus().equals(Orders.CANCELLED)) {
            return;
        }

        if (order.getStatus().equals(Orders.COMPLETED)) {
            throw new OrderBusinessException("订单已完成，无法取消");
        }

        order.setStatus(Orders.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        //乐观锁
        int update = orderMapper.cancelWithVersion(orderId, order.getVersion(), Orders.CANCELLED);
        if (update == 0) {
            Orders latest = orderMapper.getById(orderId);
            if (latest != null && Objects.equals(latest.getStatus(), Orders.CANCELLED)) {
                return;
            }
            throw new OrderBusinessException("订单取消失败，请重试");
        }

        // 取消订单释放已核销的优惠券
        couponService.releaseCoupons(orderId);

        // 发送WebSocket消息通知管理端（按照现有格式）
        Map map = new HashMap();
        map.put("type", 3); // 1表示来单提醒 2表示客户催单 3表示用户取消订单
        map.put("orderId", orderId);
        map.put("content", "订单号：" + order.getNumber());
        
        String jsonStr = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonStr);
        log.info("发送订单取消通知到管理端: {}", jsonStr);
    }

    /**
     * 再来一单
     * @param orderId
     */
    public void againSubmit(Long orderId) {
        Orders order = orderMapper.getById(orderId);
        if (order == null) {
            throw new OrderBusinessException("找不到订单");
        }
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        if (!userId.equals(order.getUserId())) {
            throw new OrderBusinessException("订单不属于当前用户");
        }
        shoppingCartService.batchToCart(orderId);
    }

    /**
     * 客户催单
     * @param orderId
     */
    public void reminder(Long orderId) {
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        Orders order = orderMapper.getById(orderId);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException("不是当前用户 userId = " + userId +" 的订单 order = " + orderId);
        }
        Map map = new HashMap();
        map.put("type", 2); // 1表示来单提醒 2表示客户催单
        map.put("orderId", orderId);
        map.put("content", "订单号：" + order.getNumber());

        String jsonStr = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonStr);
    }

    /**
     * 配送完成（模拟用）
     * @param id 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeDelivery(Long id) {
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        Orders order = orderMapper.getById(id);
        if (order == null) {
            throw new OrderBusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException("非法操作：不是当前用户的订单");
        }
        log.info("配送完成操作，订单id: {}", id);

        int count = orderMapper.updateStatusByCondition(id, Orders.DELIVERY_IN_PROGRESS, Orders.COMPLETED);
        if (count == 0) {
            log.warn("配送完成失败，订单状态不为派送中，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("配送完成失败，订单状态不是派送中（当前状态：" + order.getStatus() + "）");
        }
        log.info("配送完成成功，订单id: {}", id);
    }


    private OrderVO fillOrderVO(List<OrderDetail> orderDetails, Orders order) {
        //OrderDetail转为map 键为OrderId
        Map<Long, List<OrderDetail>> detailMap = orderDetails == null ? Collections.emptyMap() :
                orderDetails.stream().collect(Collectors.groupingBy(OrderDetail::getOrderId));

        OrderVO res = new OrderVO();
        BeanUtils.copyProperties(order, res);

        //获取订单对应的明细
        List<OrderDetail> details = detailMap.get(order.getId());
        if (details == null || details.isEmpty()) {
            log.warn("id为{}的订单不存在明细", order.getId());
            res.setOrderDetailList(new ArrayList<>());
            res.setOrderDishes(""); // 没有明细时设为空字符串，避免前端显示 null
        } else {
            res.setOrderDetailList(details);
            //拼接orderDishes字段
            String orderDishes = details
                    .stream()
                    .map(d -> d.getName() + " x" + d.getNumber())
                    .collect(Collectors.joining("，"));
            res.setOrderDishes(orderDishes);
        }
        return res;
    }

    private OrderVO fillOrderVOWithDetails(List<OrderDetail> orderDetails, OrderVO orderVO) {
        //OrderDetail转为map 键为OrderId
        Map<Long, List<OrderDetail>> detailMap = orderDetails == null ? Collections.emptyMap() :
                orderDetails.stream().collect(Collectors.groupingBy(OrderDetail::getOrderId));

        //获取订单对应的明细
        List<OrderDetail> details = detailMap.get(orderVO.getId());
        if (details == null || details.isEmpty()) {
            log.warn("id为{}的订单不存在明细", orderVO.getId());
            orderVO.setOrderDetailList(new ArrayList<>());
            orderVO.setOrderDishes(""); // 没有明细时设为空字符串，避免前端显示 null
        } else {
            orderVO.setOrderDetailList(details);
            //拼接orderDishes字段
            String orderDishes = details
                    .stream()
                    .map(d -> d.getName() + " x" + d.getNumber())
                    .collect(Collectors.joining("，"));
            orderVO.setOrderDishes(orderDishes);
        }
        return orderVO;
    }

    /**
     * 解析优惠券id字符串（逗号分隔）为id列表
     */
    private List<Long> parseCouponIds(String couponIds) {
        if (couponIds == null || couponIds.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(couponIds.split(","))
                .filter(s -> !s.trim().isEmpty())
                .map(s -> Long.valueOf(s.trim()))
                .collect(Collectors.toList());
    }
}
