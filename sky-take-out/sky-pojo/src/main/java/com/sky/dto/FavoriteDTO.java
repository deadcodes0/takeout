package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 收藏DTO
 */
@Data
public class FavoriteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    //菜品id
    private Long dishId;

    //套餐id
    private Long setmealId;
}