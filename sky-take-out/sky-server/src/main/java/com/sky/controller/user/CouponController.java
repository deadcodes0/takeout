package com.sky.controller.user;

import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CouponService;
import com.sky.vo.CouponVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户端-优惠券接口
 */
@RestController
@RequestMapping("/user/coupon")
@Api(tags = "C端-优惠券接口")
@Slf4j
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 用户领券
     */
    @PostMapping("/receive")
    @ApiOperation("领取优惠券")
    public Result receiveCoupon(Long id) {
        couponService.receiveCoupon(id);
        return Result.success();
    }

    /**
     * 可领取的优惠券列表
     */
    @GetMapping("/available")
    @ApiOperation("可领取的优惠券列表")
    public Result<List<CouponVO>> listAvailable() {
        return couponService.listAvailable();
    }

    /**
     * 我的优惠券列表（status 0-未用 1-已用 2-过期，不传查全部）
     */
    @GetMapping("/list")
    @ApiOperation("我的优惠券列表")
    public Result<PageResult> myCoupons(Integer status,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(couponService.myCoupons(status, page, pageSize));
    }
}
