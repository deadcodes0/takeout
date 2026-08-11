package com.sky.mapper;

import com.sky.entity.CouponTemplate;
import com.sky.entity.UserCoupon;
import com.sky.vo.CouponVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CouponMapper {

    @Select("select * from coupon_template where id = #{templateId}")
    CouponTemplate selectByTemplateId(Long templateId);

    /** 查询可领取的优惠券模板：启用 + 有效期内 + 有库存 */
    List<CouponTemplate> listAvailableTemplates();

    /** 管理端：分页查询所有优惠券模板（含停用/过期） */
    List<CouponTemplate> listAllTemplates();

    /** 查询当前用户已领取过的券模板id集合（用于 hasClaimed 标记） */
    @Select("select template_id from user_coupon where user_id = #{userId}")
    List<Long> selectClaimedTemplateIds(@Param("userId") Long userId);

    /** 新增券模板，回填主键 */
    Integer insertTemplate(CouponTemplate couponTemplate);

    /** 新增用户优惠券（异步落库） */
    Integer insertUserCoupon(UserCoupon userCoupon);

    /** 模板库存-1（带库存>0 防扣负） */
    Integer updateRemainingStock(@Param("templateId") Long templateId);

    /** 按id+用户查用户优惠券，用于下单校验 */
    List<UserCoupon> selectUserCouponsByIds(@Param("ids") List<Long> ids, @Param("userId") Long userId);

    /** 用户优惠券列表（PageHelper 分页） */
    List<CouponVO> listUserCoupons(@Param("userId") Long userId, @Param("status") Integer status);

    /** 支付成功核销：仅当券仍为未使用状态时置为已使用，返回受影响行数 */
    Integer updateStatusToUsed(@Param("ids") List<Long> ids, @Param("userId") Long userId,
                               @Param("orderId") Long orderId, @Param("now") LocalDateTime now);

    /** 订单取消/拒单时释放该订单已核销的优惠券 */
    Integer releaseByOrderId(@Param("orderId") Long orderId);

    /** 懒过期兜底：把某用户已过有效期的未使用券置为过期 */
    Integer markExpiredForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /** 定时任务：按id批量把过期的未使用券置为过期（仅 status=0 才更新，幂等） */
    Integer markExpiredByIds(@Param("ids") List<Long> ids);
}
