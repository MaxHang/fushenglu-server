package com.fushenglu.game.usercharacter.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新角色信息DTO - 用于服务层
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCharacterDTO {

    // ========== 元数据字段（配置相关） ==========
    /**
     * 种族ID
     */
    private Integer raceId;

    /**
     * 境界ID
     */
    private Integer realmId;

    /**
     * 角色等级ID
     */
    private Integer characterLevelId;

    /**
     * 体型ID
     */
    private Integer bodyId;

    /**
     * 职业ID
     */
    private Integer careerId;

    /**
     * 神通ID
     */
    private Integer superPowerId;

    /**
     * 气运ID
     */
    private Integer luckId;

    /**
     * 特征ID
     */
    private Integer featureId;

    /**
     * 道心ID
     */
    private Integer natureId;

    /**
     * 信仰ID
     */
    private Integer beliefId;

    /**
     * 相貌ID
     */
    private Integer appearanceId;

    /**
     * 人物传记-出身ID
     */
    private Integer biographyBirthId;

    /**
     * 人物传记-契机ID
     */
    private Integer biographyChanceId;

    /**
     * 人物传记-经历ID
     */
    private Integer biographyExperienceId;

    // ========== 动态数据字段（用户可自定义） ==========
    /**
     * 角色名称
     */
    private String name;

    /**
     * 神通等级
     */
    private Integer superPowerLevel;

    /**
     * 肤色
     */
    private String fuSe;

    /**
     * 发型
     */
    private String faXing;

    /**
     * 瞳色
     */
    private String tongSe;

    /**
     * 额外描述
     */
    private String extraDesc;

    /**
     * 师承
     */
    private String teacher;

    /**
     * 门派
     */
    private String sect;

    /**
     * 当前使用称号（关系表ID）
     */
    private Long currCharacterTitleId;

    // ========== 游戏逻辑字段 ==========
    /**
     * 是否抽过特征
     */
    private Integer isFeatureExtracted;

    /**
     * 经验值
     */
    private Long expr;

    /**
     * 未分配属性点
     */
    private Integer unallocatedAp;

    /**
     * 未分配的人物能力点
     */
    private Integer unallocatedAttribSpecPoints;

    /**
     * 未分配的技能点
     */
    private Integer unallocatedSkillPoints;
}

