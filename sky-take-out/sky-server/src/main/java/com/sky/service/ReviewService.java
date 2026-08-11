package com.sky.service;

import com.sky.dto.ReviewDTO;

public interface ReviewService {

    /**
     * 提交评价
     * @param reviewDTO
     */
    void submitReview(ReviewDTO reviewDTO);
}