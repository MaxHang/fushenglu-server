package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Schema(description = "创建房间请求参数")
@Data
public class CreateRoomRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 7048721510349549696L;

    @Schema(description = "房间名称", example = "欢乐斗地主")
    @NotBlank(message = "房间名称不能为空")
    private String name;

    @Schema(description = "模组ID", example = "1")
    @NotNull(message = "模组ID不能为空")
    @Min(value = 0, message = "模组ID不能为负数")
    private Long modId;
}
