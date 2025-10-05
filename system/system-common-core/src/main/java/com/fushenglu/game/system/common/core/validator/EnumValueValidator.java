package com.fushenglu.game.system.common.core.validator;

import com.fushenglu.game.system.common.core.validator.annotation.EnumValue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Method;
import java.util.Objects;

/**
 * @author MaxHang
 */
public class EnumValueValidator implements ConstraintValidator<EnumValue, Object> {

    private Class<? extends Enum<?>> enumClass;
    private String enumMethod;

    @Override
    public void initialize(EnumValue enumValue) {
        this.enumClass = enumValue.enumClass();
        this.enumMethod = enumValue.enumMethod();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // null值由@NotNull验证
        }

        try {
            Enum<?>[] enumConstants = enumClass.getEnumConstants();
            Method method = enumClass.getMethod(enumMethod);

            for (Enum<?> enumConstant : enumConstants) {
                if (Objects.equals(method.invoke(enumConstant), value)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}