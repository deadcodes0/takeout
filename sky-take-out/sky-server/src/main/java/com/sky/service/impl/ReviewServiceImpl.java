package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ReviewDTO;
import com.sky.entity.Orders;
import com.sky.entity.Review;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReviewMapper;
import com.sky.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 提交评价
     * @param reviewDTO
     */
    @Override
    public void submitReview(ReviewDTO reviewDTO) {
        if (reviewDTO == null) {
            throw new IllegalArgumentException("reviewDTO为空！");
        }

        Long orderId = reviewDTO.getOrderId();
        if (orderId == null) {
            throw new IllegalArgumentException("订单id为空！");
        }

        Integer score = reviewDTO.getScore();
        if (score == null || score < 1 || score > 5) {
            throw new IllegalArgumentException("评分必须在1-5之间！");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new UserNotLoginException(MessageConstant.USER_NOT_LOGIN);
        }

        // 检查订单是否存在且属于当前用户
        Orders order = orderMapper.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在！");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只能评价自己的订单！");
        }

        // 检查订单状态是否为已完成（状态5）
        if (order.getStatus() != 5) {
            throw new IllegalArgumentException("只能评价已完成的订单！");
        }

        // 检查是否已经评价过
        Review existingReview = reviewMapper.getByOrderId(orderId);
        if (existingReview != null) {
            throw new IllegalArgumentException("该订单已评价，不能重复评价！");
        }

        Review review = Review.builder()
                .orderId(orderId)
                .userId(userId)
                .score(score)
                .comment(reviewDTO.getComment())
                .createTime(LocalDateTime.now())
                .build();

        reviewMapper.insert(review);
        log.info("用户{}提交评价成功: orderId={}, score={}", userId, orderId, score);
    }
}