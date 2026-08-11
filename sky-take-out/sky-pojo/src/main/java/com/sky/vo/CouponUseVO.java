package com.sky.vo;

import com.sky.enumeration.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 下单时单张优惠券的核销快照
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponUseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户优惠券id */
    private Long id;

    /** 券名称 */
    private String name;

    /** 优惠类型 */
    private DiscountType discountType;

    /** 优惠值（元或折扣率） */
    private BigDecimal discountValue;

    /** 使用门槛 */
    private BigDecimal minAmount;

    /** 本单实际优惠金额 */
    private BigDecimal discount;
}
