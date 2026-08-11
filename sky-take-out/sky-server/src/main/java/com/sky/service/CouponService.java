package com.sky.service;

import com.sky.entity.CouponTemplate;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.vo.CouponUseVO;
import com.sky.vo.CouponVO;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    /** 用户领券 */
    void receiveCoupon(Long id);

    /** 可领取的优惠券列表 */
    Result<List<CouponVO>> listAvailable();

    /** 我的优惠券分页列表 */
    PageResult myCoupons(Integer status, int page, int pageSize);

    /** 商家/平台创建优惠券模板，并初始化秒杀 Redis 库存 */
    void createCoupon(CouponTemplate couponTemplate);

    /** 管理端：分页查询所有优惠券模板 */
    PageResult listAll(Integer page, Integer pageSize);

    /** MQ 消费：异步落库用户优惠券 */
    void receiveMessage(String message);

    /** 下单校验 + 计算优惠金额，返回每张券核销快照 */
    List<CouponUseVO> calculateDiscount(List<Long> ids, Long userId, BigDecimal goodsAmount);

    /** 支付成功核销优惠券 */
    void useCoupons(List<Long> ids, Long userId, Long orderId);

    /** 订单取消/拒单释放优惠券 */
    void releaseCoupons(Long orderId);

    /** 定时任务：从 Redis ZSet 弹出到期券批量置过期 */
    void processExpiredCoupon();
}
