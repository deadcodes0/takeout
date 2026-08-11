package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 评价DTO
 */
@Data
public class ReviewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    //订单id
    private Long orderId;

    //评分（1-5）
    private Integer score;

    //评价内容
    private String comment;
}