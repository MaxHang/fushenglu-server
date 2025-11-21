package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色劫数响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色劫数响应")
public class CharacterDisasterResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 2891521820817759409L;

    @Schema(description = "关系ID", example = "4001")
    private String id;

    @Schema(description = "劫数定义ID", example = "301")
    private Long disasterId;

    @Schema(description = "劫数名称", example = "心魔劫")
    private String disasterName;

    @Schema(description = "遭遇时间")
    private Date createdAt;
}

