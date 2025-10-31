package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
    private String roomName;
}
