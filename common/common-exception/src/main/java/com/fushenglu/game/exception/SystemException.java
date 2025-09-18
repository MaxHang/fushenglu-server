package com.fushenglu.game.exception;

/**
 * @author MaxHang
 * @date 2025/9/17 16:56
 * @description: 自定义系统异常基类
 */
public class SystemException extends RuntimeException {
    public SystemException(String message) {
        super(message);
    }
}
