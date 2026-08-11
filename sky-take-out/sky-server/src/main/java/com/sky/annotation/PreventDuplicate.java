package com.sky.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PreventDuplicate {
    // 锁前缀（如 "order:create"）
    String prefix() default "";
    // 防重窗口时间，默认3秒
    int expireSeconds() default 3;

}
