package com.sky.enumeration;

import lombok.Getter;

/**
 * 优惠类型：FIXED-固定金额，PERCENT-折扣
 * <p>MyBatis 默认 EnumTypeHandler 按枚举名存取</p>
 */
@Getter
public enum DiscountType {
    FIXED("固定金额"),
    PERCENT("折扣");

    private final String desc;

    DiscountType(String desc) {
        this.desc = desc;
    }
}
