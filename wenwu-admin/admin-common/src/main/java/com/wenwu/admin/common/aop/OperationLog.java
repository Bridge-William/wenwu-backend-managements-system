package com.wenwu.admin.common.aop;

import com.wenwu.admin.common.enums.OperationType;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {
    String value() default "";
    OperationType type() default OperationType.OTHER;
}
