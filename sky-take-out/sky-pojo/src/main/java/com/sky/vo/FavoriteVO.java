package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 收藏菜品VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //菜品或套餐名称
    private String name;

    //菜品价格
    private BigDecimal price;

    //图片
    private String image;

    //描述信息
    private String description;

    //菜品id
    private Long dishId;

    //套餐id
    private Long setmealId;

    //类型：1-菜品 2-套餐
    private Integer type;
}