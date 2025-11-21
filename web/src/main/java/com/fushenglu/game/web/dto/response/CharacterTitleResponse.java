package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色称号响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色称号响应")
public class CharacterTitleResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "关系ID", example = "5001")
    private String id;

    @Schema(description = "称号名称", example = "剑仙")
    private String name;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;
}

