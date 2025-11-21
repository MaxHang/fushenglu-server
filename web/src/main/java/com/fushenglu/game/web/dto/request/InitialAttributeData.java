package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 初始属性数据 - 用于角色创建时指定属性初始点数
 * @author MaxHang
 */
@Schema(description = "初始属性数据")
@Data
public class InitialAttributeData implements Serializable {

    @Serial
    private static final long serialVersionUID = -6844623941217982152L;

    @Schema(description = "属性定义ID", example = "1")
    @NotNull(message = "属性ID不能为空")
    @Min(value = 0, message = "属性ID不能为负数")
    private Integer id;

    @Schema(description = "初始等级", example = "1")
    @NotNull(message = "属性初始等级不能为空")
    @Positive(message = "属性初始等级必须为正数")
    private Integer level;

    @Schema(description = "初始点数（可以为负数，表示debuff）", example = "5")
    @NotNull(message = "初始点数不能为空")
    private Integer points;

    @Schema(description = "该属性的最大点数", example = "15")
    @NotNull(message = "最大点数不能为空")
    private Integer maxPoints;

    @Schema(description = "该属性的最小点数", example = "-15")
    @NotNull(message = "最小点数不能为空")
    private Integer minPoints;
}

