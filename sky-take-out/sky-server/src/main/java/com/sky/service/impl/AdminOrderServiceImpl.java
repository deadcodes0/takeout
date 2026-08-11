package com.sky.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.dto.OrderRequest;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.result.PageResult;
import com.sky.service.AdminOrderService;
import com.sky.service.CouponService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class  AdminOrderServiceImpl implements AdminOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private CouponService couponService;

    private static final String SEPARATOR = ",";

    private static final String NUMBER_SEPARATOR = "x";

    /**
     * 订单统计
     * @return
     */
    public OrderStatisticsVO statistics() {
        //待接单数量（状态为2）
        Integer toBeConfirmed = orderMapper.countByStatus(Orders.TO_BE_CONFIRMED);
        toBeConfirmed = toBeConfirmed == null ? 0 : toBeConfirmed;

        //待派送数量（状态为3）
        Integer confirmed = orderMapper.countByStatus(Orders.CONFIRMED);
        confirmed = confirmed == null ? 0 : confirmed;

        //派送中数量（状态为4）
        Integer deliveryInProgress = orderMapper.countByStatus(Orders.DELIVERY_IN_PROGRESS);
        deliveryInProgress = deliveryInProgress == null ? 0 : deliveryInProgress;

        return OrderStatisticsVO.builder()
                .toBeConfirmed(toBeConfirmed)
                .confirmed(confirmed)
                .deliveryInProgress(deliveryInProgress)
                .build();
    }

    /**
     * 订单搜索
     * @param queryDTO
     * @return
     */
    public PageResult conditionSearch(OrdersPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());

        if (queryDTO.getBeginTime() != null && queryDTO.getEndTime() != null) {
            if (queryDTO.getEndTime().isBefore(queryDTO.getBeginTime())) {
                throw new OrderBusinessException("结束时间不能早于开始时间");
            }
            queryDTO.setEndTime(queryDTO.getEndTime().plusDays(1));
        }

        List<Orders> orders = orderMapper.getByConditions(queryDTO);
        //分页查询接口应该返回空列表，而不是抛出业务异常。前端调用搜索，没有结果时展示“暂无数据”即可。
        if (orders.isEmpty()) {
            return new PageResult(0, Collections.emptyList());
        }
        List<OrderDetail> orderDetails = orderDetailMapper.getByOrders(orders);

        //OrderDetail转为map 键为OrderId
        Map<Long, List<OrderDetail>> detailMap = orderDetails.stream().
                collect(Collectors.groupingBy(OrderDetail::getOrderId));

        //组装OrderVO
        List<OrderVO> res = new ArrayList<>();
        for (Orders order : orders) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(order, orderVO);

            orderVO.setOrderDishes(fillOrderDishes(detailMap.get(order.getId())));
            res.add(orderVO);
        }
        return new PageResult(new PageInfo<>(orders).getTotal(), res);
    }

    /**
     * 查询订单详情
     * @param orderId
     * @return OrderVO
     */
    public OrderVO orderDetails(Long orderId) {
//        防御内部调用：orderDetails 方法可能被 Service 内部其他方法调用，或者被单元测试直接调用，
//        这些调用方可能会传入 null。如果这是一个内部可访问的公共方法，加上防御性判断是好的实践。
        if (orderId == null || orderId < 1) {
            throw new OrderBusinessException("订单号不合法");
        }
        OrderVO res = orderMapper.selectOrderDetailById(orderId);
        if(res == null) {
            throw new OrderBusinessException("查询不到订单");
        }
        res.setOrderDishes(fillOrderDishes(res.getOrderDetailList()));
        return res;
    }

    /**
     * 接单
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("订单id不能为空");
        }
        log.info("接单操作，订单id: {}", id);

        int count = orderMapper.updateStatusByCondition(id, Orders.TO_BE_CONFIRMED, Orders.CONFIRMED);
        if (count == 0) {
            Orders order = orderMapper.getById(id);
            if (order == null) {
                log.warn("接单失败，订单不存在，id: {}", id);
                throw new OrderBusinessException("订单不存在");
            }
            log.warn("接单失败，订单状态不为待确认，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("接单失败，订单状态不是待确认（当前状态：" + order.getStatus() + "）");
        }
        log.info("接单成功，订单id: {}", id);
    }

    /**
     * 开始配送
     * @param id 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delivery(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("订单id不能为空");
        }
        log.info("开始配送操作，订单id: {}", id);

        int count = orderMapper.deliverOrder(id, Orders.CONFIRMED, Orders.DELIVERY_IN_PROGRESS);
        if (count == 0) {
            Orders order = orderMapper.getById(id);
            if (order == null) {
                log.warn("开始配送失败，订单不存在，id: {}", id);
                throw new OrderBusinessException("订单不存在");
            }
            log.warn("开始配送失败，订单状态不为已接单，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("开始配送失败，订单状态不是已接单（当前状态：" + order.getStatus() + "）");
        }
        log.info("开始配送成功，订单id: {}", id);
    }

    /**
     * 填充OrderDishes字段
     * @param orderDetailList
     * @return String
     */
    private String fillOrderDishes(List<OrderDetail> orderDetailList) {
        if (orderDetailList != null && !orderDetailList.isEmpty()) {
            //拼接菜品名称字段
            return orderDetailList.stream()
                    .map(d -> d.getName() + NUMBER_SEPARATOR + d.getNumber())
                    .collect(Collectors.joining(SEPARATOR));
        } else {
            //无明细
            return "";
        }
    }

    /**
     * 完成订单
     * @param id 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("订单id不能为空");
        }
        log.info("完成订单操作，订单id: {}", id);

        int count = orderMapper.updateStatusByCondition(id, Orders.DELIVERY_IN_PROGRESS, Orders.COMPLETED);
        if (count == 0) {
            Orders order = orderMapper.getById(id);
            if (order == null) {
                log.warn("完成订单失败，订单不存在，id: {}", id);
                throw new OrderBusinessException("订单不存在");
            }
            log.warn("完成订单失败，订单状态不为派送中，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("完成订单失败，订单状态不是派送中（当前状态：" + order.getStatus() + "）");
        }
        log.info("完成订单成功，订单id: {}", id);
    }

    /**
     * 取消订单
     * @param orderRequest 包含订单ID和取消原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(OrderRequest orderRequest) {
        if (orderRequest == null || orderRequest.getId() == null) {
            throw new IllegalArgumentException("订单id不能为空");
        }
        Long id = orderRequest.getId();
        String cancelReason = orderRequest.getCancelReason();
        log.info("取消订单操作，订单id: {}, 取消原因: {}", id, cancelReason);

        Orders order = orderMapper.getById(id);
        if (order == null) {
            log.warn("取消订单失败，订单不存在，id: {}", id);
            throw new OrderBusinessException("订单不存在");
        }

        // 只有待接单(2)、已接单(3)、派送中(4)状态的订单可以取消
        if (order.getStatus() != Orders.TO_BE_CONFIRMED && 
            order.getStatus() != Orders.CONFIRMED && 
            order.getStatus() != Orders.DELIVERY_IN_PROGRESS) {
            log.warn("取消订单失败，订单状态不允许取消，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("当前订单状态不允许取消（当前状态：" + order.getStatus() + "）");
        }

        // 更新订单状态为已取消，记录取消原因和取消时间
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(Orders.CANCELLED);
        updateOrder.setCancelReason(cancelReason);
        updateOrder.setCancelTime(LocalDateTime.now());
        
        orderMapper.update(updateOrder);
        // 取消订单释放已核销的优惠券
        couponService.releaseCoupons(id);
        log.info("取消订单成功，订单id: {}", id);
    }

    /**
     * 拒单
     * @param orderRequest 包含订单ID和拒绝原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void rejection(OrderRequest orderRequest) {
        if (orderRequest == null || orderRequest.getId() == null) {
            throw new IllegalArgumentException("订单id不能为空");
        }
        Long id = orderRequest.getId();
        String rejectionReason = orderRequest.getRejectionReason();
        log.info("拒单操作，订单id: {}, 拒绝原因: {}", id, rejectionReason);

        Orders order = orderMapper.getById(id);
        if (order == null) {
            log.warn("拒单失败，订单不存在，id: {}", id);
            throw new OrderBusinessException("订单不存在");
        }

        // 只有待接单(2)状态的订单可以拒绝
        if (order.getStatus() != Orders.TO_BE_CONFIRMED) {
            log.warn("拒单失败，订单状态不为待接单，当前状态: {}, id: {}", order.getStatus(), id);
            throw new OrderBusinessException("拒单失败，订单状态不是待接单（当前状态：" + order.getStatus() + "）");
        }

        // 更新订单状态为已取消，记录拒绝原因和取消时间
        Orders updateOrder = new Orders();
        updateOrder.setId(id);
        updateOrder.setStatus(Orders.CANCELLED);
        updateOrder.setRejectionReason(rejectionReason);
        updateOrder.setCancelTime(LocalDateTime.now());
        
        orderMapper.update(updateOrder);
        // 拒单释放已核销的优惠券
        couponService.releaseCoupons(id);
        log.info("拒单成功，订单id: {}", id);
    }
}
