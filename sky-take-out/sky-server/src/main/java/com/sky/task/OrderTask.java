package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.service.CouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.sky.entity.Orders.*;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CouponService couponService;

    //默认超时时长
    private final static Integer DEFAULT_TIMEOUT_SECOND = 15 * 60;

    @Scheduled(cron = "0 * * * * ?")
    public void processTimeOutOrder() {
        log.info("定时处理超时订单{}, 超时阈值{}", LocalDateTime.now(), DEFAULT_TIMEOUT_SECOND);
        int count = orderMapper.cancelTimeout(DEFAULT_TIMEOUT_SECOND, CANCELLED, UN_PAID, PENDING_PAYMENT);
        log.info("取消{}个超时订单", count);
    }

    /**
     * 每天凌晨1点执行：将打烊后仍未送达的订单自动完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processUnfinishedOrder() {
        //每天凌晨一点定时处理
        log.info("每天{}定时处理未完成订单", LocalDateTime.now());
        //昨天的打烊时间
        LocalDateTime lastTime = LocalDateTime.now().minusDays(1);
        //更新订单状态：从派送中=>已完成
        int count = orderMapper.completeUnfinishedOrders(COMPLETED, DELIVERY_IN_PROGRESS, lastTime);
        log.info("已将 {} 个打烊后未送达的派送中订单更新为已完成", count);
    }

    /**
     * 每5分钟：从 Redis ZSet 弹出到期的优惠券批量置为过期（DB 侧 status=0 保证幂等）
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void processExpiredCoupon() {
        couponService.processExpiredCoupon();
    }
}
