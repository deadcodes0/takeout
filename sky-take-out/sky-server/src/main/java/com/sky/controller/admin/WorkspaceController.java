package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverviewVO;
import com.sky.vo.OrderOverviewVO;
import com.sky.vo.SetmealOverviewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台Controller
 */
@RestController
@RequestMapping("/admin/workspace")
@Api(tags = "管理端-工作台接口")
@Slf4j
public class WorkspaceController {

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 获取今日营业数据
     * @return
     */
    @GetMapping("/businessData")
    @ApiOperation("获取今日营业数据")
    public Result<BusinessDataVO> getBusinessData() {
        log.info("获取今日营业数据");
        BusinessDataVO businessDataVO = workspaceService.getBusinessData();
        return Result.success(businessDataVO);
    }

    /**
     * 获取订单概览数据
     * @return
     */
    @GetMapping("/overviewOrders")
    @ApiOperation("获取订单概览数据")
    public Result<OrderOverviewVO> getOrderOverview() {
        log.info("获取订单概览数据");
        OrderOverviewVO orderOverviewVO = workspaceService.getOrderOverview();
        return Result.success(orderOverviewVO);
    }

    /**
     * 获取菜品概览数据
     * @return
     */
    @GetMapping("/overviewDishes")
    @ApiOperation("获取菜品概览数据")
    public Result<DishOverviewVO> getDishOverview() {
        log.info("获取菜品概览数据");
        DishOverviewVO dishOverviewVO = workspaceService.getDishOverview();
        return Result.success(dishOverviewVO);
    }

    /**
     * 获取套餐概览数据
     * @return
     */
    @GetMapping("/overviewSetmeals")
    @ApiOperation("获取套餐概览数据")
    public Result<SetmealOverviewVO> getSetmealOverview() {
        log.info("获取套餐概览数据");
        SetmealOverviewVO setmealOverviewVO = workspaceService.getSetmealOverview();
        return Result.success(setmealOverviewVO);
    }
}