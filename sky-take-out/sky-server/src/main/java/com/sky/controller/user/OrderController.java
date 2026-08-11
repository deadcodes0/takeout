package com.sky.controller.user;

import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.UserOrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("/user/order")
@Api(tags = "C端-订单接口")
@Slf4j
public class OrderController {

    @Autowired
    private UserOrderService userOrderService;

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @PostMapping("/submit")
    @ApiOperation("用户下单")
    public Result<OrderSubmitVO> submitOrder(@RequestBody @Valid OrdersSubmitDTO ordersSubmitDTO) {
        OrderSubmitVO res = userOrderService.submitOrder(ordersSubmitDTO);
        return Result.success(res);
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    @PutMapping("/payment")
    @ApiOperation("订单支付")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付：{}", ordersPaymentDTO);
        OrderPaymentVO orderPaymentVO = userOrderService.payment(ordersPaymentDTO);
        log.info("生成预支付交易单：{}", orderPaymentVO);
        return Result.success(orderPaymentVO);
    }


    /**
     * 分页查询历史订单
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    @GetMapping("/historyOrders")
    @ApiOperation("分页查询历史订单")
    public Result<PageResult> pageHistoryOrders(@NotNull(message = "page字段不能为空") Integer page, @NotNull(message = "pageSize字段不能为空") Integer pageSize, Integer status) {
        PageResult pageResult = userOrderService.page(page, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @GetMapping("/orderDetail/{id}")
    @ApiOperation("查询订单详情")
    public Result<OrderVO> orderDetail(@PathVariable("id") Long id) {
        OrderVO res = userOrderService.orderDetail(id);
        return Result.success(res);
    }

    /**
     * 取消订单
     * @param id
     * @return
     */
    @PutMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result cancelOrder(@NotNull @PathVariable("id") Long id) {
        log.info("用户取消订单{}", id);
        userOrderService.cancelOrder(id);
        return Result.success();
    }


    /**
     * 再来一单
     * @param orderId
     * @return
     */
    @PostMapping("/repetition/{id}")
    @ApiOperation("再来一单")
    public Result againSubmit(@NotNull @PathVariable("id") Long orderId) {
        userOrderService.againSubmit(orderId);
        return Result.success();
    }

    /**
     * 客户催单
     * @param orderId
     * @return
     */
    @GetMapping("/reminder/{id}")
    @ApiOperation("催单")
    public Result reminder(@NotNull(message = "订单id不能为空") @PathVariable("id") Long orderId) {
        userOrderService.reminder(orderId);
        return Result.success();
    }

    /**
     * 配送完成（模拟用）
     * @param id 订单ID
     * @return
     */
    @PutMapping("/completeDelivery/{id}")
    @ApiOperation("配送完成")
    public Result completeDelivery(@NotNull @PathVariable("id") Long id) {
        log.info("配送完成，订单id: {}", id);
        userOrderService.completeDelivery(id);
        return Result.success();
    }


}
