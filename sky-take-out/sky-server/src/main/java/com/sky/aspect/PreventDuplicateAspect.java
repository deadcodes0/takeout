package com.sky.aspect;

import com.sky.annotation.PreventDuplicate;
import com.sky.exception.BusinessException;
import com.sky.utils.UserInfoUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

@Component
@Aspect
@Slf4j
public class PreventDuplicateAspect {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Around("@annotation(preventDuplicate)")
    public Object around(ProceedingJoinPoint joinPoint, PreventDuplicate preventDuplicate) throws Throwable {
        // 1. 生成唯一的防重Key
        String key = generateKey(joinPoint, preventDuplicate);
        //value 改为唯一标识（如 UUID），删除前先比较 value 是否为本请求设置，相同时才删除。
        String token = UUID.randomUUID().toString();
        // 2. 执行 SET key value NX EX expireSeconds
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, token, Duration.ofSeconds(preventDuplicate.expireSeconds()));
        if (Boolean.FALSE.equals(success)) {
            log.warn("重复请求被拦截，key = {}", key);
            throw new BusinessException("操作太频繁，请稍后再试");
        }

        try {
            // 3. 放行业务逻辑
            return joinPoint.proceed();
        } catch (Exception e) {
            // 业务异常时，删除防重Key（允许重试）
            // 只有自己的 token 才删除
            String current = redisTemplate.opsForValue().get(key);
            if (token.equals(current)) {
                redisTemplate.delete(key);
            }
            throw e;
        }
        // 注意：正常完成时不要删除Key，让它自动过期
    }

    private String generateKey(JoinPoint joinPoint, PreventDuplicate preventDuplicate) {
        // 支持SpEL表达式，解析方法参数
        // 简单起见，可以组合：prefix + ":" + 用户ID + ":" + 方法名
        Long userId = UserInfoUtil.getCurrentUserIdOrThrow();
        String methodName = joinPoint.getSignature().toShortString();
        return preventDuplicate.prefix() + ":" + userId + ":" + methodName;
    }
}
