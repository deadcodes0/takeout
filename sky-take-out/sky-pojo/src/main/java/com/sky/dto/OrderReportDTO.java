package com.sky.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReportDTO implements Serializable {

    //日期
    private LocalDate date;

    //每日订单数
    private Integer orderCount;

    //每日有效订单数
    private Integer validOrderCount;

}