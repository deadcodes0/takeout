package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverviewVO;
import com.sky.vo.OrderOverviewVO;
import com.sky.vo.SetmealOverviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 工作台Service实现类
 */
@Service
@Slf4j
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 获取今日营业数据
     * @return
     */
    public BusinessDataVO getBusinessData() {
        //获取今日日期
        LocalDate today = LocalDate.now();
        LocalDateTime begin = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);

        //查询今日营业额（已完成订单的总金额）
        Double turnover = orderMapper.sumAmountByStatusAndTime(Orders.COMPLETED, begin, end);
        turnover = turnover == null ? 0.0 : turnover;

        //查询今日有效订单数（已完成订单数量）
        Integer validOrderCount = orderMapper.countByStatusAndTime(Orders.COMPLETED, begin, end);
        validOrderCount = validOrderCount == null ? 0 : validOrderCount;

        //查询今日总订单数
        Integer totalOrderCount = orderMapper.countByTime(begin, end);
        totalOrderCount = totalOrderCount == null ? 0 : totalOrderCount;

        //计算订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount > 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount.doubleValue();
        }

        //计算平均客单价
        Double unitPrice = 0.0;
        if (validOrderCount > 0) {
            unitPrice = turnover / validOrderCount.doubleValue();
        }

        //查询今日新增用户数
        Integer newUsers = userMapper.countByTime(begin, end);
        newUsers = newUsers == null ? 0 : newUsers;

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    /**
     * 获取订单概览数据
     * @return
     */
    public OrderOverviewVO getOrderOverview() {
        //待接单数量（状态为2）
        Integer waitingOrders = orderMapper.countByStatus(Orders.TO_BE_CONFIRMED);
        waitingOrders = waitingOrders == null ? 0 : waitingOrders;

        //待派送数量（状态为3）
        Integer deliveredOrders = orderMapper.countByStatus(Orders.CONFIRMED);
        deliveredOrders = deliveredOrders == null ? 0 : deliveredOrders;

        //已完成数量（状态为5）
        Integer completedOrders = orderMapper.countByStatus(Orders.COMPLETED);
        completedOrders = completedOrders == null ? 0 : completedOrders;

        //已取消数量（状态为6）
        Integer cancelledOrders = orderMapper.countByStatus(Orders.CANCELLED);
        cancelledOrders = cancelledOrders == null ? 0 : cancelledOrders;

        //全部订单数量
        Integer allOrders = orderMapper.countAll();
        allOrders = allOrders == null ? 0 : allOrders;

        return OrderOverviewVO.builder()
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .allOrders(allOrders)
                .build();
    }

    /**
     * 获取菜品概览数据
     * @return
     */
    public DishOverviewVO getDishOverview() {
        //已启售数量（状态为1）
        Integer sold = dishMapper.countByStatus(1);
        sold = sold == null ? 0 : sold;

        //已停售数量（状态为0）
        Integer discontinued = dishMapper.countByStatus(0);
        discontinued = discontinued == null ? 0 : discontinued;

        return DishOverviewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }

    /**
     * 获取套餐概览数据
     * @return
     */
    public SetmealOverviewVO getSetmealOverview() {
        //已启售数量（状态为1）
        Integer sold = setmealMapper.countByStatus(1);
        sold = sold == null ? 0 : sold;

        //已停售数量（状态为0）
        Integer discontinued = setmealMapper.countByStatus(0);
        discontinued = discontinued == null ? 0 : discontinued;

        return SetmealOverviewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }
}