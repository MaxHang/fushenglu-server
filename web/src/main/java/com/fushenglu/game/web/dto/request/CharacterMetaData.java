package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 角色元数据 - 包含所有静态配置相关的Id
 * @author MaxHang
 */

@Schema(description = "角色元数据")
@Data
public class CharacterMetaData implements Serializable {
    @Serial
    private static final long serialVersionUID = 896910105062677322L;

    @Schema(description = "服务器Id", example = "0")
    @NotNull(message = "服务器Id不能为空")
    @Min(value = 0, message = "服务器Id不能为负数")
    private Integer serverId;

    @Schema(description = "角色头像Id", example = "0")
    @Min(value = 0, message = "角色头像Id不能为负数")
    private Long avatarId;

    @Schema(description = "种族Id", example = "1")
    @NotNull(message = "种族Id不能为空")
    @Min(value = 0, message = "种族Id不能为负数")
    private Integer raceId;

    @Schema(description = "境界Id", example = "1")
    @NotNull(message = "境界Id不能为空")
    @Min(value = 0, message = "境界Id不能为负数")
    private Integer realmId;

    @Schema(description = "角色等级Id", example = "1")
    @NotNull(message = "角色等级Id不能为空")
    @Min(value = 0, message = "角色等级Id不能为负数")
    private Integer characterLevelId;

    @Schema(description = "体型Id", example = "1")
    @NotNull(message = "体型Id不能为空")
    @Min(value = 0, message = "体型Id不能为负数")
    private Integer bodyId;

    @Schema(description = "职业Id", example = "1")
    @NotNull(message = "职业Id不能为空")
    @Min(value = 0, message = "职业Id不能为负数")
    private Integer careerId;

    @Schema(description = "神通Id", example = "1")
    @NotNull(message = "神通Id不能为空")
    @Min(value = 0, message = "神通Id不能为负数")
    private Integer superPowerId;

    @Schema(description = "气运Id", example = "1")
    @NotNull(message = "气运Id不能为空")
    @Min(value = 0, message = "气运Id不能为负数")
    private Integer luckId;

    @Schema(description = "特征Id", example = "1")
    @NotNull(message = "特征Id不能为空")
    @Min(value = 0, message = "特征Id不能为负数")
    private Integer featureId;

    @Schema(description = "道心Id", example = "1")
    @NotNull(message = "道心Id不能为空")
    @Min(value = 0, message = "道心Id不能为负数")
    private Integer natureId;

    @Schema(description = "信仰Id", example = "1000")
    @NotNull(message = "信仰Id不能为空")
    @Min(value = 0, message = "信仰Id不能为负数")
    private Integer beliefId;

    @Schema(description = "相貌Id", example = "1")
    @NotNull(message = "相貌Id不能为空")
    @Min(value = 0, message = "相貌Id不能为负数")
    private Integer appearanceId;

    @Schema(description = "人物传记-出身Id", example = "1")
    @NotNull(message = "人物传记-出身Id不能为空")
    @Min(value = 0, message = "人物传记-出身Id不能为负数")
    private Integer biographyBirthId;

    @Schema(description = "人物传记-契机Id", example = "1")
    @NotNull(message = "人物传记-契机Id不能为空")
    @Min(value = 0, message = "人物传记-契机Id不能为负数")
    private Integer biographyChanceId;

    @Schema(description = "人物传记-经历Id", example = "1")
    @NotNull(message = "人物传记-经历Id不能为空")
    @Min(value = 0, message = "人物传记-经历Id不能为负数")
    private Integer biographyExperienceId;

    @Schema(description = "初始属性列表（包含属性Id和初始点数）")
    @Valid
    private List<InitialAttributeData> attributeSeq;

    @Schema(description = "技能Id列表", example = "[]")
    private List<Integer> skillIdSeq;

    @Schema(description = "机缘Id列表", example = "[]")
    private List<Integer> chanceIdSeq;

    @Schema(description = "劫数Id列表", example = "[]")
    private List<Integer> disasterIdSeq;
}

