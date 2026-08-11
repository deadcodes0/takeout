package com.sky.controller.admin;

import com.sky.entity.CouponTemplate;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CouponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端-优惠券接口
 */
@RestController
@RequestMapping("/admin/coupon")
@Api(tags = "管理端-优惠券接口")
@Slf4j
public class AdminCouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 创建优惠券
     */
    @PostMapping
    @ApiOperation("创建优惠券")
    public Result createCoupon(@RequestBody CouponTemplate couponTemplate) {
        log.info("创建优惠券：{}", couponTemplate);
        couponService.createCoupon(couponTemplate);
        return Result.success();
    }

    /**
     * 分页查询所有优惠券模板
     */
    @GetMapping("/page")
    @ApiOperation("分页查询优惠券列表")
    public Result<PageResult> page(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(couponService.listAll(page, pageSize));
    }
}
