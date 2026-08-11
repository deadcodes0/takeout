package com.sky.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

// 用于接收每日营业额数据
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyTurnoverDTO {
    private LocalDate date;      // 例如 "2026-06-01"
    private BigDecimal turnover;  // 当日总营业额
    // getter/setter 省略
}