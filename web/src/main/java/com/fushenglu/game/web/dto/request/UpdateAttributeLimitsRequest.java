package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新属性上下限请求
 * @author MaxHang
 */
@Data
@Schema(description = "更新属性上下限请求")
public class UpdateAttributeLimitsRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1234567890123456793L;

    @Schema(description = "最大点数", example = "9999")
    @NotNull(message = "最大点数不能为空")
    private Integer maxPoints;

    @Schema(description = "最小点数", example = "-9999")
    @NotNull(message = "最小点数不能为空")
    private Integer minPoints;
}
