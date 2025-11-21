package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色列表响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色列表响应")
public class CharacterListResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 3219644740054374945L;

    @Schema(description = "角色ID", example = "10001")
    private String id;

    @Schema(description = "角色名称", example = "张三丰")
    private String name;

    @Schema(description = "头像ID" , example = "1")
    private Long avatarId;

    @Schema(description = "种族ID", example = "1")
    private Long raceId;

    @Schema(description = "境界ID", example = "1")
    private Long realmId;

    @Schema(description = "角色等级", example = "1")
    private Long characterLevelId;

    @Schema(description = "职业ID", example = "1")
    private Long careerId;

    @Schema(description = "角色的阳神属性数值", example = "1001")
    private Long yang;

    @Schema(description = "角色的阴魂属性数值", example = "1001")
    private Long yin;

    @Schema(description = "经验值", example = "1000")
    private Long expr;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;
}

