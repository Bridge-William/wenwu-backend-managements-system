package com.wenwu.admin.auth.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * 支持类级别和方法级别，AOP 中同时拦截 @within 和 @annotation
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 所需权限编码，如 "artifact:delete"
     */
    String value() default "";
}
