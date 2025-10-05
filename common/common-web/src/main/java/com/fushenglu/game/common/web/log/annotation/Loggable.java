package com.fushenglu.game.common.web.log.annotation;


import com.fushenglu.game.common.core.enums.OperatorType;

import java.lang.annotation.*;

/**
 * @author MaxHang
 * @date 2025/9/20 19:20
 * @description: 日志注解
 *
 */
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Documented
public @interface Loggable {
    /**
     * 操作描述
     */
    String description() default "";

    /**
     * 操作类型（0其他1增2删3查4改5导入6导出）
     */
    OperatorType operatorType() default OperatorType.OTHER;

    /**
     * 屏蔽请求/响应参数
     */
    String[] maskParams() default {};
}
