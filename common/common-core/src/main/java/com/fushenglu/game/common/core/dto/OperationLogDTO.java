package com.fushenglu.game.common.core.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Data
@Builder
public class OperationLogDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 273054246878900674L;

    // 业务信息
    private String description;
    private Integer operatorType;

    // 请求信息
    private String uri;
    private String requestMethod;
    private String classMethod;
    private String params;

    // 用户信息
    private Long userId;
    private String ip;
    private String location;

    // 结果信息
    private Integer result; // 0-正常, 1-异常
    private String jsonResult;
    private Long executionTime;
    private String exceptionInfo;

}
