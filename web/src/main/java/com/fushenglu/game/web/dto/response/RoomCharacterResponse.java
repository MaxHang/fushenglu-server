package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 角色列表响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色列表响应")
public class RoomCharacterResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 3219644740054374945L;

    @Schema(description = "角色ID", example = "10001")
    private String id;

    @Schema(description = "用户ID", example = "10001")
    private String userId;

    @Schema(description = "角色名称", example = "张三丰")
    private String name;

    @Schema(description = "是否是房主", example = "true")
    private Boolean isCreator;
}

