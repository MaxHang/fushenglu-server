package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.validator.annotation.EnumValue;
import com.fushenglu.game.usercharacter.api.enums.SubResourceAction;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 更新角色子资源请求（Integer 值版本）
 * 用于处理需要整数类型值的子资源更新，如点数、数量等
 * @author MaxHang
 */
@Data
@Schema(description = "更新角色子资源请求（Integer 值版本）")
public class UpdateCharacterSubResourceInt {

    @Schema(description = "操作的值（整数类型）", example = "5")
    @Min(value = 0, message = "值必须为正整数")
    private Integer value;

    @Schema(description = "操作动作：1-增加，2-减少，3-修改，4-删除", example = "1")
    @EnumValue(enumClass = SubResourceAction.class, message = "操作动作必须合法")
    private Integer action;

    @Schema(description = "等级（只能是当前等级或当前等级+1）", example = "2")
    @Positive(message = "等级必须为正整数")
    private Integer level;
}

