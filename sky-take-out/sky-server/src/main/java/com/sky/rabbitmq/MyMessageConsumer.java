package com.sky.rabbitmq;

import com.rabbitmq.client.Channel;
import com.sky.service.CouponService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * RabbitMQ 消息消费者：异步落库用户优惠券
 */
@Component
@Slf4j
public class MyMessageConsumer {

    @Resource
    private CouponService couponService;

    @SneakyThrows
    @RabbitListener(queues = InitRabbitMqBean.QUEUE, ackMode = "MANUAL")
    public void receiveMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("receiveMessage message = {}", message);
        try {
            couponService.receiveMessage(message);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("优惠券落库失败：{}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
