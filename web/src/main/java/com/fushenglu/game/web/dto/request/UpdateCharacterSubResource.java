package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.validator.annotation.EnumValue;
import com.fushenglu.game.usercharacter.api.enums.SubResourceAction;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 更新角色子资源请求（String 值版本）
 * 用于处理需要字符串类型值的子资源更新，如描述、名称等
 * @author MaxHang
 */
@Data
@Schema(description = "更新角色子资源请求（String 值版本）")
public class UpdateCharacterSubResource {

    @Schema(description = "操作的值（字符串类型）", example = "某个描述或名称")
    private String value;

    @Schema(description = "操作动作：1-增加，2-减少，3-修改，4-删除", example = "3")
    @EnumValue(enumClass = SubResourceAction.class, message = "操作动作必须合法")
    private Integer action;

    @Schema(description = "等级（只能是当前等级或当前等级+1）", example = "1")
    private Integer level;
}
