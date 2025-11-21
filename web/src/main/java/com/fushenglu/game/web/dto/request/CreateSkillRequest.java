package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建角色技能请求
 * @author MaxHang
 */
@Data
@Schema(description = "创建角色技能请求")
public class CreateSkillRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1234567890123456790L;

    @Schema(description = "技能定义ID", example = "101", required = true)
    @NotNull(message = "技能定义ID不能为空")
    @Positive(message = "技能定义ID必须为正整数")
    private Long skillId;

    @Schema(description = "初始等级", example = "1")
    @Positive(message = "等级必须为正整数")
    private Integer level;
}

