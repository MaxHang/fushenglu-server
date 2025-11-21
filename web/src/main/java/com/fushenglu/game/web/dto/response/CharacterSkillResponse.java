package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色技能响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色技能响应")
public class CharacterSkillResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "关系ID", example = "2001")
    private String id;

    @Schema(description = "技能定义ID", example = "101")
    private Long skillId;

    @Schema(description = "技能名称", example = "火球术")
    private String skillName;

    @Schema(description = "技能等级", example = "3")
    private Integer level;

    @Schema(description = "学会时间")
    private Date createdAt;

    @Schema(description = "升级时间")
    private Date updatedAt;
}

