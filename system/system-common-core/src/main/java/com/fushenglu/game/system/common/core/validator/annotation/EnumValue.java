package com.fushenglu.game.system.common.core.validator.annotation;

import com.fushenglu.game.system.common.core.validator.EnumValueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * @author MaxHang
 */
@Target({ElementType.FIELD, ElementType.PARAMETER}) // 注解可以应用于字段和参数
@Retention(RetentionPolicy.RUNTIME) // 注解在运行时保留，以便通过反射读取
@Constraint(validatedBy = EnumValueValidator.class) // 指定验证器类
@Documented
public @interface EnumValue {
    String message() default "枚举值不正确";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    /**
     * 目标枚举类
     */
    Class<? extends Enum<?>> enumClass();

    /**
     * 枚举中用于验证的方法名，默认为getCode
     */
    String enumMethod() default "getCode";
}
