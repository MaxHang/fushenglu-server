package com.fushenglu.game.common.core.base;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 * @date 2025/9/17 16:59
 * @description: 响应信息主体
 */
@Getter
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -3386070602827035863L;

    /**
     * 成功状态码
     */
    public static final int SUCCESS = ReturnCode.SUCCESS.getCode();

    /**
     * 成功响应值
     */
    public static final String SUCCESS_MSG = ReturnCode.SUCCESS.getMsg();

    /**
     * 失败状态码
     */
    public static final int FAIL = ReturnCode.FAIL.getCode();

    /**
     * 失败响应值
     */
    public static final String FAIL_MSG = ReturnCode.FAIL.getMsg();

    /**
     * 警告状态码
     */
    public static final int WARN = ReturnCode.WARN.getCode();

    /**
     * 警告响应值
     */
    public static final String WARN_MSG = ReturnCode.WARN.getMsg();

    /**
     * 消息状态码
     */
    private final int code;

    /**
     * 消息内容
     */
    private final String msg;

    /**
     * 数据对象
     */
    private final T data;

    /**
     * 构造方法
     */
    private R(T data, int code, String msg) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    private static <T> R<T> restResult(T data, int code, String msg) {
        return new R<>(data, code, msg);
    }

    /**
     * 是否失败
     */
    public static <T> Boolean isError(R<T> ret) {
        return FAIL == ret.getCode();
    }

    /**
     * 是否成功
     */
    public static <T> Boolean isSuccess(R<T> ret) {
        return SUCCESS == ret.getCode();
    }

    // todo 成功响应方法
    public static <T> R<T> ok() {
        return restResult(null, SUCCESS, SUCCESS_MSG);
    }


    public static <T> R<T> ok(T data) {
        return restResult(data, SUCCESS, SUCCESS_MSG);
    }


    public static <T> R<T> ok(String msg) {
        return restResult(null, SUCCESS, msg);
    }


    public static <T> R<T> ok(String msg, T data) {
        return restResult(data, SUCCESS, msg);
    }


    // todo 失败响应方法
    public static <T> R<T> fail() {
        return restResult(null, FAIL, FAIL_MSG);
    }

    public static <T> R<T> fail(String msg) {
        return restResult(null, FAIL, msg);
    }

    public static <T> R<T> fail(T data) {
        return restResult(data, FAIL, FAIL_MSG);
    }

    public static <T> R<T> fail(String msg, T data) {
        return restResult(data, FAIL, msg);
    }

    public static <T> R<T> fail(int code, String msg) {
        return restResult(null, code, msg);
    }

    public static <T> R<T> fail(ReturnCode returnCode) {
        return restResult(null, returnCode.getCode(), returnCode.getMsg());
    }

    public static <T> R<T> fail(T data, ReturnCode returnCode) {
        return restResult(data, returnCode.getCode(), returnCode.getMsg());
    }

    // todo 警告响应方法
    public static <T> R<T> warn() {
        return restResult(null, WARN, WARN_MSG);
    }

    public static <T> R<T> warn(String msg) {
        return restResult(null, WARN, msg);
    }

    public static <T> R<T> warn(String msg, T data) {
        return restResult(data, WARN, msg);
    }

    // todo 空响应方法
    public static <T> R<T> empty() {
        return null;
    }
}
