package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 角色信息响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色信息响应参数")
public class CharacterInfoResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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

    @Schema(description = "体型ID", example = "1")
    private Long bodyId;

    @Schema(description = "职业ID", example = "1")
    private Long careerId;

    @Schema(description = "神通ID", example = "1")
    private Long superPowerId;

    @Schema(description = "气运ID", example = "1")
    private Long luckId;

    @Schema(description = "特征ID", example = "1")
    private Long featureId;

    @Schema(description = "道心ID", example = "1")
    private Long natureId;

    @Schema(description = "信仰ID", example = "1000")
    private Long beliefId;

    @Schema(description = "相貌ID", example = "1")
    private Long appearanceId;

    @Schema(description = "人物传记-出身ID", example = "1")
    private Long biographyBirthId;

    @Schema(description = "人物传记-契机ID", example = "1")
    private Long biographyChanceId;

    @Schema(description = "人物传记-经历ID", example = "1")
    private Long biographyExperienceId;

    @Schema(description = "神通等级", example = "1")
    private Integer superPowerLevel;

    @Schema(description = "肤色", example = "白皙")
    private String fuSe;

    @Schema(description = "发型", example = "长发")
    private String faXing;

    @Schema(description = "瞳色", example = "黑色")
    private String tongSe;

    @Schema(description = "额外描述", example = "身材魁梧")
    private String extraDesc;

    @Schema(description = "师承", example = "无")
    private String teacher;

    @Schema(description = "门派", example = "无")
    private String sect;

    @Schema(description = "当前使用称号ID，关系ID", example = "666666666")
    private String currCharacterTitleId;

    @Schema(description = "是否抽取特征 (0-未抽取, 1-已抽取)", example = "0")
    private Integer isFeatureExtracted;

    @Schema(description = "经验值", example = "0")
    private Long expr;

    @Schema(description = "未分配的属性点", example = "0")
    private Integer unallocatedAp;

    @Schema(description = "未分配的人物能力点", example = "0")
    private Integer unallocatedAttribSpecPoints;

    @Schema(description = "未分配的技能点", example = "0")
    private Integer unallocatedSkillPoints;

    @Schema(description = "属性关系ID列表", example = "[1001, 1002, 1003]")
    private List<String> attributeIdSeq;

    @Schema(description = "技能关系ID列表", example = "[2001, 2002, 2003]")
    private List<String> skillIdSeq;

    @Schema(description = "机缘关系ID列表", example = "[3001, 3002]")
    private List<String> chanceIdSeq;

    @Schema(description = "劫数关系ID列表", example = "[4001]")
    private List<String> disasterIdSeq;

    @Schema(description = "称号关系ID列表", example = "[4001]")
    private List<String> titleIdSeq;

    // ===== 新增：子资源详情列表 =====
    @Schema(description = "属性详情列表")
    private List<CharacterAttributeResponse> attributes;

    @Schema(description = "技能详情列表")
    private List<CharacterSkillResponse> skills;

    @Schema(description = "机缘详情列表")
    private List<CharacterChanceResponse> chances;

    @Schema(description = "劫数详情列表")
    private List<CharacterDisasterResponse> disasters;

    @Schema(description = "称号详情列表")
    private List<CharacterTitleResponse> titles;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
