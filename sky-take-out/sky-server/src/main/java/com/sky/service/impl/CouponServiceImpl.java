package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.context.BaseContext;
import com.sky.entity.CouponTemplate;
import com.sky.entity.UserCoupon;
import com.sky.enumeration.DiscountType;
import com.sky.exception.BusinessException;
import com.sky.mapper.CouponMapper;
import com.sky.rabbitmq.InitRabbitMqBean;
import com.sky.rabbitmq.MyMessageProducer;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CouponService;
import com.sky.vo.CouponUseVO;
import com.sky.vo.CouponVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CouponServiceImpl implements CouponService {

    private static final DefaultRedisScript<Long> SCRIPT;
    static {
        SCRIPT = new DefaultRedisScript<>();
        SCRIPT.setResultType(Long.class);
        SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
    }

    /** 优惠券过期 ZSet：member=用户券id，score=有效期截止时间戳(秒) */
    private static final String COUPON_EXPIRE_ZSET = "coupon:expire";
    /** 每次弹出处理的过期券批量大小 */
    private static final int EXPIRE_BATCH = 100;
    /** 单次定时任务最多处理的过期券数量 */
    private static final int MAX_PROCESS_PER_RUN = 1000;

    @Resource
    private CouponMapper couponMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private MyMessageProducer myMessageProducer;

    @Override
    public void receiveCoupon(Long id) {
        // 先校验模板可用性与有效期 这里走的是数据库索引，查得比较快
        // 优化方向可以加redis缓存
        CouponTemplate template = couponMapper.selectByTemplateId(id);
        if (template == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (template.getStatus() == null || template.getStatus() != 1) {
            throw new BusinessException("优惠券未启用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (template.getValidStartTime() != null && now.isBefore(template.getValidStartTime())) {
            throw new BusinessException("优惠券尚未到领取时间");
        }
        if (template.getValidEndTime() != null && now.isAfter(template.getValidEndTime())) {
            throw new BusinessException("优惠券已过期");
        }

        Long userId = BaseContext.getCurrentId();
        String orderKey = "seckill:order:" + id;
        String stockKey = "seckill:stock:" + id;
        List<String> keys = Arrays.asList(stockKey, orderKey);
        int limit = template.getPerUserLimit() == null ? 1 : template.getPerUserLimit();
        // 执行lua脚本，获取领券资格
        Long execute = stringRedisTemplate.execute(SCRIPT, keys, String.valueOf(userId), String.valueOf(limit));
        if (execute == null) {
            throw new BusinessException("领券失败，请重试");
        }
        if (execute == -1) {
            throw new BusinessException("库存不足");
        }
        if (execute == -2) {
            throw new BusinessException("不能重复领取");
        }
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setTemplateId(id);
        userCoupon.setUserId(userId);
        myMessageProducer.sendMessage(InitRabbitMqBean.EXCHANGE, InitRabbitMqBean.ROUTING_KEY, JSON.toJSONString(userCoupon));
    }

    @Override
    public Result<List<CouponVO>> listAvailable() {
        Long userId = BaseContext.getCurrentId();
        List<CouponTemplate> templates = couponMapper.listAvailableTemplates();
        List<Long> claimed = couponMapper.selectClaimedTemplateIds(userId);
        Set<Long> claimedSet = claimed == null ? Collections.<Long>emptySet() : new HashSet<>(claimed);
        List<CouponVO> vos = new ArrayList<>();
        for (CouponTemplate t : templates) {
            CouponVO vo = new CouponVO();
            BeanUtils.copyProperties(t, vo);
            vo.setHasClaimed(claimedSet.contains(t.getId()));
            vos.add(vo);
        }
        return Result.success(vos);
    }

    @Override
    public PageResult myCoupons(Integer status, int page, int pageSize) {
        Long userId = BaseContext.getCurrentId();
        // 懒过期兜底：保证过期券展示为过期状态（覆盖 ZSet 未覆盖的历史数据/Redis 丢失场景）
        couponMapper.markExpiredForUser(userId, LocalDateTime.now());
        PageHelper.startPage(page, pageSize);
        List<CouponVO> list = couponMapper.listUserCoupons(userId, status);
        return new PageResult(((Page<CouponVO>) list).getTotal(), list);
    }

    @Override
    public void createCoupon(CouponTemplate couponTemplate) {
        LocalDateTime now = LocalDateTime.now();
        couponTemplate.setCreateTime(now);
        couponTemplate.setUpdateTime(now);
        if (couponTemplate.getStatus() == null) {
            couponTemplate.setStatus(1);
        }
        if (couponTemplate.getPerUserLimit() == null) {
            couponTemplate.setPerUserLimit(1);
        }
        if (couponTemplate.getRemainingStock() == null) {
            couponTemplate.setRemainingStock(couponTemplate.getTotalStock());
        }
        couponMapper.insertTemplate(couponTemplate);
        // 初始化秒杀 Redis 库存
        stringRedisTemplate.opsForValue().set("seckill:stock:" + couponTemplate.getId(),
                String.valueOf(couponTemplate.getTotalStock()));
        stringRedisTemplate.delete("seckill:order:" + couponTemplate.getId());
    }

    @Override
    public PageResult listAll(Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<CouponTemplate> list = couponMapper.listAllTemplates();
        return new PageResult(((Page<CouponTemplate>) list).getTotal(), list);
    }

    @Override
    @Transactional
    public void receiveMessage(String message) {
        log.info("接收到消息：{}", message);
        UserCoupon userCoupon = JSON.parseObject(message, UserCoupon.class);
        CouponTemplate coupon = couponMapper.selectByTemplateId(userCoupon.getTemplateId());
        if (coupon == null) {
            log.error("券模板不存在, templateId={}", userCoupon.getTemplateId());
            return;
        }
        userCoupon.setName(coupon.getName());
        userCoupon.setImage(coupon.getImage());
        userCoupon.setDescription(coupon.getDescription());
        userCoupon.setIsStackable(coupon.getIsStackable());
        userCoupon.setDiscountType(coupon.getDiscountType());
        userCoupon.setDiscountValue(coupon.getDiscountValue());
        userCoupon.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
        userCoupon.setMinAmount(coupon.getMinAmount());
        userCoupon.setValidStartTime(coupon.getValidStartTime());
        userCoupon.setValidEndTime(coupon.getValidEndTime());
        userCoupon.setStatus(0);
        userCoupon.setCreateTime(LocalDateTime.now());

        try {
            couponMapper.insertUserCoupon(userCoupon);
        } catch (DuplicateKeyException e) {
            // 唯一索引兜底，重复领取直接忽略
            log.info("重复领取，忽略: userId={}, templateId={}", userCoupon.getUserId(), userCoupon.getTemplateId());
            return;
        }
        couponMapper.updateRemainingStock(userCoupon.getTemplateId());
        // 写入过期ZSet（score=有效期截止时间戳），供定时任务弹出批量置过期
        long expireAt = userCoupon.getValidEndTime().atZone(ZoneId.systemDefault()).toEpochSecond();
        stringRedisTemplate.opsForZSet().add(COUPON_EXPIRE_ZSET, String.valueOf(userCoupon.getId()), expireAt);
    }

    @Override
    public List<CouponUseVO> calculateDiscount(List<Long> ids, Long userId, BigDecimal goodsAmount) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<UserCoupon> coupons = couponMapper.selectUserCouponsByIds(ids, userId);
        if (coupons.size() != ids.size()) {
            throw new BusinessException("优惠券不存在或不属于当前用户");
        }
        LocalDateTime now = LocalDateTime.now();
        List<CouponUseVO> used = new ArrayList<>();
        for (UserCoupon c : coupons) {
            String name = c.getName() == null ? "" : c.getName();
            if (c.getStatus() == null || c.getStatus() != 0) {
                throw new BusinessException("优惠券[" + name + "]不可使用");
            }
            if (now.isBefore(c.getValidStartTime()) || now.isAfter(c.getValidEndTime())) {
                throw new BusinessException("优惠券[" + name + "]不在有效期内");
            }
            BigDecimal minAmount = c.getMinAmount() == null ? BigDecimal.ZERO : c.getMinAmount();
            if (goodsAmount.compareTo(minAmount) < 0) {
                throw new BusinessException("订单金额未达到优惠券[" + name + "]使用门槛");
            }
            BigDecimal discount;
            if (c.getDiscountType() == DiscountType.PERCENT) {
                // discountValue 为折扣率（支付比例），如 0.85 表示打85折，优惠 15%
                discount = goodsAmount.multiply(BigDecimal.ONE.subtract(c.getDiscountValue()));
                if (c.getMaxDiscountAmount() != null && discount.compareTo(c.getMaxDiscountAmount()) > 0) {
                    discount = c.getMaxDiscountAmount();
                }
            } else {
                discount = c.getDiscountValue();
            }
            if (discount == null) {
                discount = BigDecimal.ZERO;
            }
            if (discount.compareTo(BigDecimal.ZERO) < 0) {
                discount = BigDecimal.ZERO;
            }
            if (discount.compareTo(goodsAmount) > 0) {
                discount = goodsAmount;
            }
            used.add(CouponUseVO.builder()
                    .id(c.getId())
                    .name(c.getName())
                    .discountType(c.getDiscountType())
                    .discountValue(c.getDiscountValue())
                    .minAmount(minAmount)
                    .discount(discount)
                    .build());
        }
        // 不可叠加限制：多张券时要求所有均为可叠加券
        if (used.size() > 1) {
            boolean allStackable = coupons.stream()
                    .allMatch(c -> c.getIsStackable() != null && c.getIsStackable() == 1);
            if (!allStackable) {
                throw new BusinessException("所选优惠券不支持叠加使用");
            }
        }
        return used;
    }

    @Override
    public void useCoupons(List<Long> ids, Long userId, Long orderId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        Integer updated = couponMapper.updateStatusToUsed(ids, userId, orderId, LocalDateTime.now());
        if (updated == null || updated != ids.size()) {
            throw new BusinessException("优惠券状态异常，请刷新后重试");
        }
    }

    @Override
    public void releaseCoupons(Long orderId) {
        if (orderId == null) {
            return;
        }
        couponMapper.releaseByOrderId(orderId);
    }

    @Override
    public void processExpiredCoupon() {
        long now = System.currentTimeMillis() / 1000;
        int processed = 0;
        while (processed < MAX_PROCESS_PER_RUN) {
            // 按 score（有效期截止时间戳）<= now 弹出过期用户券id，最多一批
            Set<String> members = stringRedisTemplate.opsForZSet()
                    .rangeByScore(COUPON_EXPIRE_ZSET, 0, now, 0, EXPIRE_BATCH);
            if (members == null || members.isEmpty()) {
                break;
            }
            List<Long> ids = members.stream().map(Long::valueOf).collect(Collectors.toList());
            couponMapper.markExpiredByIds(ids);
            // 处理完即移除（DB 侧 status=0 保证幂等），避免重复处理
            stringRedisTemplate.opsForZSet().remove(COUPON_EXPIRE_ZSET, members.toArray());
            processed += ids.size();
        }
        if (processed > 0) {
            log.info("优惠券过期处理：共{}张", processed);
        }
    }
}
