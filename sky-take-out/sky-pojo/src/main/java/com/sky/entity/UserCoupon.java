package com.sky.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sky.enumeration.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券（领取后的券，冗余模板核心字段作为快照）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCoupon {

    private Long id;

    /** 关联的券模板ID */
    private Long templateId;

    /** 用户ID */
    private Long userId;

    // ===== 冗余模板核心字段 =====

    private String name;

    private String image;

    private String description;

    private Integer isStackable;

    private DiscountType discountType;

    private BigDecimal discountValue;

    /** 折扣券最大优惠金额上限 (快照) */
    private BigDecimal maxDiscountAmount;

    private BigDecimal minAmount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    // ===== 使用状态 =====

    /** 使用状态: 0-未使用, 1-已使用, 2-已过期 */
    private Integer status;

    /** 使用时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime useTime;

    /** 关联订单ID */
    private Long orderId;

    /** 领取时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
