package com.springboot2.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @description 免登录校验注解。标注在类上时，该类下所有接口都跳过登录校验；
 * 标注在方法上时，仅该方法跳过登录校验。方法级优先级高于类级
 *
 * @author hhuabin
 * @date 2026-12-15
 */
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface IgnoreAuth {
}
