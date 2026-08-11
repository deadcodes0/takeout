-- =====================================================================
-- 优惠券功能建表脚本（仿 takeout-main，适配 sky-take-out 单店铺模型）
-- 数据库：sky_take_out
-- 执行前请确认已切换到 sky_take_out 数据库
-- =====================================================================

USE sky_take_out;

-- ----------------------------
-- 1. 优惠券模板表
-- ----------------------------
DROP TABLE IF EXISTS `coupon_template`;
CREATE TABLE `coupon_template` (
    `id`                  BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                VARCHAR(100)   NOT NULL COMMENT '券名称',
    `image`               VARCHAR(255)   DEFAULT NULL COMMENT '券面图',
    `description`         VARCHAR(500)   DEFAULT NULL COMMENT '描述',
    `is_stackable`        TINYINT        NOT NULL DEFAULT 0 COMMENT '是否可叠加: 0-不可叠加, 1-可叠加',
    `discount_type`       VARCHAR(20)    NOT NULL COMMENT '优惠类型: FIXED-固定金额, PERCENT-折扣',
    `discount_value`      DECIMAL(10,2)  NOT NULL COMMENT '优惠值(元或折扣率，PERCENT时为支付比例如0.85)',
    `max_discount_amount` DECIMAL(10,2)  DEFAULT NULL COMMENT '折扣券最大优惠金额上限(PERCENT时生效)',
    `min_amount`          DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '最低消费金额门槛',
    `valid_start_time`    DATETIME       NOT NULL COMMENT '有效期开始',
    `valid_end_time`      DATETIME       NOT NULL COMMENT '有效期结束',
    `total_stock`         INT            NOT NULL COMMENT '总发行量',
    `remaining_stock`     INT            NOT NULL COMMENT '剩余库存',
    `per_user_limit`      INT            NOT NULL DEFAULT 1 COMMENT '每人限领张数',
    `status`              TINYINT        NOT NULL DEFAULT 1 COMMENT '模板状态: 1-启用, 0-停用',
    `create_time`         DATETIME       NOT NULL COMMENT '创建时间',
    `update_time`         DATETIME       NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status_valid` (`status`, `valid_start_time`, `valid_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板';

-- ----------------------------
-- 2. 用户优惠券表（领取后的券，冗余模板核心字段作为快照）
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
    `id`                  BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `template_id`         BIGINT         NOT NULL COMMENT '关联券模板ID',
    `user_id`             BIGINT         NOT NULL COMMENT '用户ID',
    `name`                VARCHAR(100)   DEFAULT NULL COMMENT '券名称(快照)',
    `image`               VARCHAR(255)   DEFAULT NULL COMMENT '券面图(快照)',
    `description`         VARCHAR(500)   DEFAULT NULL COMMENT '描述(快照)',
    `is_stackable`        TINYINT        DEFAULT NULL COMMENT '是否可叠加(快照)',
    `discount_type`       VARCHAR(20)    DEFAULT NULL COMMENT '优惠类型(快照)',
    `discount_value`      DECIMAL(10,2)  DEFAULT NULL COMMENT '优惠值(快照)',
    `max_discount_amount` DECIMAL(10,2)  DEFAULT NULL COMMENT '最大优惠金额上限(快照)',
    `min_amount`          DECIMAL(10,2)  DEFAULT NULL COMMENT '使用门槛(快照)',
    `valid_start_time`    DATETIME       DEFAULT NULL COMMENT '有效期开始(快照)',
    `valid_end_time`      DATETIME       DEFAULT NULL COMMENT '有效期结束(快照)',
    `status`              TINYINT        NOT NULL DEFAULT 0 COMMENT '使用状态: 0-未使用, 1-已使用, 2-已过期',
    `use_time`            DATETIME       DEFAULT NULL COMMENT '使用时间',
    `order_id`            BIGINT         DEFAULT NULL COMMENT '关联订单ID',
    `create_time`         DATETIME       NOT NULL COMMENT '领取时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_template` (`user_id`, `template_id`) COMMENT '防重复领取兜底',
    KEY `idx_user_status` (`user_id`, `status`, `valid_end_time`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券';

-- ----------------------------
-- 3. orders 表增加优惠券字段
-- ----------------------------
ALTER TABLE `orders`
    ADD COLUMN `coupon_amount`    DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠券优惠金额' AFTER `tableware_status`,
    ADD COLUMN `coupon_ids`       VARCHAR(255)  DEFAULT NULL COMMENT '下单使用的用户优惠券id(逗号分隔)' AFTER `coupon_amount`,
    ADD COLUMN `coupon_snapshots` TEXT          DEFAULT NULL COMMENT '优惠券核销快照(JSON)' AFTER `coupon_ids`;
