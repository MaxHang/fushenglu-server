package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建角色机缘请求
 * @author MaxHang
 */
@Data
@Schema(description = "创建角色机缘请求")
public class CreateChanceRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1234567890123456791L;

    @Schema(description = "机缘定义ID", example = "201", required = true)
    @NotNull(message = "机缘定义ID不能为空")
    @Positive(message = "机缘定义ID必须为正整数")
    private Long chanceId;
}

