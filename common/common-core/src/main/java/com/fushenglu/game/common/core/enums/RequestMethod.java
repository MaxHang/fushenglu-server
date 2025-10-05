package com.fushenglu.game.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author MaxHang
 * @date 2025/9/20 19:22
 * @description: 日志请求方法枚举类
 */
@Getter
@AllArgsConstructor
public enum RequestMethod {

    GET("GET"),

    POST("POST"),

    PUT("PUT"),

    DELETE("DELETE"),

    PATCH("PATCH");

    private final String methodName;
}
