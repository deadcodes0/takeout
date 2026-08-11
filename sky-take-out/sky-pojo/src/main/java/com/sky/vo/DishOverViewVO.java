package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 工作台菜品概览VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishOverviewVO implements Serializable {

    //已启售数量
    private Integer sold;

    //已停售数量
    private Integer discontinued;
}