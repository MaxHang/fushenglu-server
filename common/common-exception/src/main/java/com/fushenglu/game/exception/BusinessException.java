package com.fushenglu.game.exception;

/**
 * @author MaxHang
 * @date 2025/9/17 16:55
 * @description: 自定义业务异常基类
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
