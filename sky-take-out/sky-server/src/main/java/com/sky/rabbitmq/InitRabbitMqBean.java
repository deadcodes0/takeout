package com.sky.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * 声明优惠券领取用的交换机、队列及绑定。
 * <p>由 RabbitAdmin 在连接建立时自动声明，保证监听容器启动前队列已存在。</p>
 */
@Component
public class InitRabbitMqBean {

    public static final String EXCHANGE = "coupon_exchange";
    public static final String QUEUE = "coupon_queue";
    public static final String ROUTING_KEY = "coupon.receive";

    @Bean
    public DirectExchange couponExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue couponQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding couponBinding(Queue couponQueue, DirectExchange couponExchange) {
        return BindingBuilder.bind(couponQueue).to(couponExchange).with(ROUTING_KEY);
    }
}
