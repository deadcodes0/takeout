package com.sky.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrderRequest;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import com.sky.vo.OrderVOAdmin;

import java.util.List;

public interface AdminOrderService {
    /**
     * 订单统计
     * @return
     */
    OrderStatisticsVO statistics();

    /**
     * 订单搜索
     * @param queryDTO
     * @return
     */
    PageResult conditionSearch(OrdersPageQueryDTO queryDTO);

    /**
     * 查询订单详情
     * @param orderId
     * @return
     */
    OrderVO orderDetails(Long orderId);

    /**
     * 接单
     * @param id
     */
    void confirm(Long id);

    /**
     * 配送完成
     * @param id 订单ID
     */
    void delivery(Long id);

    /**
     * 完成订单
     * @param id 订单ID
     */
    void complete(Long id);

    /**
     * 取消订单
     * @param orderRequest 包含订单ID和取消原因
     */
    void cancel(OrderRequest orderRequest);

    /**
     * 拒单
     * @param orderRequest 包含订单ID和拒绝原因
     */
    void rejection(OrderRequest orderRequest);
}
