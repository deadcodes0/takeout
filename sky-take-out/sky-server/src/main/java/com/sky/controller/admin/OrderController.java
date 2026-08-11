package com.sky.controller.admin;

import com.sky.dto.OrderRequest;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.AdminOrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import com.sky.vo.OrderVOAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController("OrderAdminController")
@RequestMapping("/admin/order")
@Api(tags = "订单管理接口")
@Slf4j
public class OrderController {

    @Autowired
    private AdminOrderService adminOrderService;

    /**
     * 订单统计
     * @return
     */
    @GetMapping("/statistics")
    @ApiOperation("订单统计")
    public Result<OrderStatisticsVO> statistics() {
        log.info("订单统计");
        OrderStatisticsVO orderStatisticsVO = adminOrderService.statistics();
        return Result.success(orderStatisticsVO);
    }

    @GetMapping("/conditionSearch")
    @ApiOperation("订单搜索")
    public Result<PageResult> conditionSearch(OrdersPageQueryDTO queryDTO) {
        PageResult res = adminOrderService.conditionSearch(queryDTO);
        return Result.success(res);
    }


    /**
     * 查询订单详情
     * @param orderId
     * @return
     */
    @GetMapping("/details/{id}")
    @ApiOperation("查询订单详情")
    public Result<OrderVO> orderDetails(@PathVariable("id") Long orderId) {
        log.info("查询订单详情，订单id{}", orderId);
        OrderVO res =  adminOrderService.orderDetails(orderId);
        return Result.success(res);
    }

    @PutMapping("/confirm")
    @ApiOperation("接单")
    public Result confirm(@RequestBody @NotNull OrderRequest orderRequest) {
        adminOrderService.confirm(orderRequest.getId());
        return Result.success();
    }

    @PutMapping("/delivery/{id}")
    @ApiOperation("开始配送")
    public Result delivery(@PathVariable("id") @NotNull Long id) {
        log.info("开始配送，订单id: {}", id);
        adminOrderService.delivery(id);
        return Result.success();
    }

    /**
     * 完成订单
     * @param id 订单ID
     * @return
     */
    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    public Result complete(@PathVariable("id") @NotNull Long id) {
        log.info("完成订单，订单id: {}", id);
        adminOrderService.complete(id);
        return Result.success();
    }

    /**
     * 取消订单
     * @param orderRequest 包含订单ID和取消原因
     * @return
     */
    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    public Result cancel(@RequestBody @NotNull OrderRequest orderRequest) {
        log.info("取消订单，订单id: {}, 取消原因: {}", orderRequest.getId(), orderRequest.getCancelReason());
        adminOrderService.cancel(orderRequest);
        return Result.success();
    }

    /**
     * 拒单
     * @param orderRequest 包含订单ID和拒绝原因
     * @return
     */
    @PutMapping("/rejection")
    @ApiOperation("拒单")
    public Result rejection(@RequestBody @NotNull OrderRequest orderRequest) {
        log.info("拒单，订单id: {}, 拒绝原因: {}", orderRequest.getId(), orderRequest.getRejectionReason());
        adminOrderService.rejection(orderRequest);
        return Result.success();
    }
}
