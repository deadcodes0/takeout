package com.sky.controller.user;

import com.sky.dto.ReviewDTO;
import com.sky.result.Result;
import com.sky.service.ReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/review")
@Slf4j
@Api(tags = "C端-评价接口")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 提交评价
     * @param reviewDTO
     * @return
     */
    @PostMapping("/submit")
    @ApiOperation("提交评价")
    public Result submitReview(@RequestBody ReviewDTO reviewDTO) {
        log.info("提交评价，订单信息为：{}", reviewDTO);
        reviewService.submitReview(reviewDTO);
        return Result.success();
    }
}