package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建角色劫数请求
 * @author MaxHang
 */
@Data
@Schema(description = "创建角色劫数请求")
public class CreateDisasterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1234567890123456792L;

    @Schema(description = "劫数定义ID", example = "301", required = true)
    @NotNull(message = "劫数定义ID不能为空")
    @Positive(message = "劫数定义ID必须为正整数")
    private Long disasterId;
}

