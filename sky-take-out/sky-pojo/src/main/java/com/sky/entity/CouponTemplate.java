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
 * 优惠券模板
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponTemplate {

    private Long id;

    /** 券名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 券面图 */
    private String image;

    /** 是否可叠加: 0-不可叠加, 1-可叠加 */
    private Integer isStackable;

    /** 优惠类型: FIXED-固定金额, PERCENT-折扣 */
    private DiscountType discountType;

    /** 优惠值 (元或折扣率，PERCENT 时为支付比例，如 0.85 表示打85折) */
    private BigDecimal discountValue;

    /** 折扣券最大优惠金额上限 (PERCENT 时生效) */
    private BigDecimal maxDiscountAmount;

    /** 最低消费金额门槛 */
    private BigDecimal minAmount;

    /** 有效期开始 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    /** 有效期结束 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    /** 总发行量 */
    private Integer totalStock;

    /** 剩余库存 */
    private Integer remainingStock;

    /** 每人限领张数 */
    private Integer perUserLimit;

    /** 模板状态: 1-启用, 0-停用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
