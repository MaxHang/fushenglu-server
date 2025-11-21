package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新角色请求
 * @author MaxHang
 */
@Data
@Schema(description = "更新角色请求")
public class UpdateCharacterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -7923467013580425919L;

    @Schema(description = "种族Id", example = "1")
    private Integer raceId;

    @Schema(description = "境界Id", example = "1")
    private Integer realmId;

    @Schema(description = "角色等级Id", example = "1")
    private Integer characterLevelId;

    @Schema(description = "体型Id", example = "1")
    private Integer bodyId;

    @Schema(description = "职业Id", example = "1")
    private Integer careerId;

    @Schema(description = "神通Id", example = "1")
    private Integer superPowerId;

    @Schema(description = "气运Id", example = "1")
    private Integer luckId;

    @Schema(description = "特征Id", example = "1")
    private Integer featureId;

    @Schema(description = "道心Id", example = "1")
    private Integer natureId;

    @Schema(description = "信仰Id", example = "1000")
    private Integer beliefId;

    @Schema(description = "相貌Id", example = "1")
    private Integer appearanceId;

    @Schema(description = "人物传记-出身Id", example = "1")
    private Integer biographyBirthId;

    @Schema(description = "人物传记-契机Id", example = "1")
    private Integer biographyChanceId;

    @Schema(description = "人物传记-经历Id", example = "1")
    private Integer biographyExperienceId;

    @Schema(description = "当前使用称号ID，关系ID", example = "666666666")
    private String currCharacterTitleId;

    @Schema(description = "角色名称", example = "张三丰")
    private String name;

    @Schema(description = "神通等级", example = "1")
    private Integer superPowerLevel;

    @Schema(description = "肤色", example = "白皙")
    private String fuSe;

    @Schema(description = "发型", example = "长发")
    private String faXing;

    @Schema(description = "瞳色", example = "黑色")
    private String tongSe;

    @Schema(description = "其他描述", example = "身材魁梧")
    private String extraDesc;

    @Schema(description = "师承", example = "无")
    private String teacher;

    @Schema(description = "门派", example = "武当派")
    private String sect;

    @Schema(description = "角色是否抽过特征, 0-未抽取 1-已抽取", example = "0")
    private Integer isFeatureExtracted;

    @Schema(description = "经验", example = "9999")
    private Long expr;

    @Schema(description = "未分配属性点", example = "10")
    private Integer unallocatedAp;

    @Schema(description = "未分配的人物能力点", example = "10")
    private Integer unallocatedAttribSpecPoints;

    @Schema(description = "未分配的技能点", example = "10")
    private Integer unallocatedSkillPoints;
}

