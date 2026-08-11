package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverviewVO;
import com.sky.vo.OrderOverviewVO;
import com.sky.vo.SetmealOverviewVO;

/**
 * 工作台Service
 */
public interface WorkspaceService {

    /**
     * 获取今日营业数据
     * @return
     */
    BusinessDataVO getBusinessData();

    /**
     * 获取订单概览数据
     * @return
     */
    OrderOverviewVO getOrderOverview();

    /**
     * 获取菜品概览数据
     * @return
     */
    DishOverviewVO getDishOverview();

    /**
     * 获取套餐概览数据
     * @return
     */
    SetmealOverviewVO getSetmealOverview();
}