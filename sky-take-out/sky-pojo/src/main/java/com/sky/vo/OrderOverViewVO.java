package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 工作台订单概览VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderOverviewVO implements Serializable {

    //待接单数量
    private Integer waitingOrders;

    //待派送数量
    private Integer deliveredOrders;

    //已完成数量
    private Integer completedOrders;

    //已取消数量
    private Integer cancelledOrders;

    //全部订单数量
    private Integer allOrders;
}