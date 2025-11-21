package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户自定义角色表
 * @TableName user_characters
 */
@TableName(value ="user_characters")
@Data
public class UserCharacters {
    /**
     * 角色ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 所属用户ID
     */
    private Long userId;

    /**
     * 角色头像ID (0为空，关联头像资源表主键)
     */
    private Long avatarId;

    /**
     * 所属种族ID
     */
    private Long raceId;

    /**
     * 所属境界ID
     */
    private Long realmId;

    /**
     * 角色等级
     */
    private Long level;

    /**
     * 所属体型ID
     */
    private Long bodyId;

    /**
     * 所属职业ID
     */
    private Long careerId;

    /**
     * 超能力ID (外键，关联超能力配置表主键，0为空)
     */
    private Long superPowerId;

    /**
     * 所属气运ID
     */
    private Long luckId;

    /**
     * 所属特征ID
     */
    private Long featureId;

    /**
     * 所属道心ID
     */
    private Long natureId;

    /**
     * 所属信仰ID
     */
    private Long beliefId;

    /**
     * 所属相貌ID
     */
    private Long appearanceId;

    /**
     * 所属 人物传记-出身 ID
     */
    private Long biographyBirthId;

    /**
     * 所属 人物传记-契机 ID
     */
    private Long biographyChanceId;

    /**
     * 所属 人物传记-经历 ID
     */
    private Long biographyExperienceId;

    /**
     * 角色称号ID (0为空，关联称号配置表主键)
     */
    private Long characterTitleId;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 超能力等级 (默认1级)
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
     * 其他描述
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
     * 角色是否抽过特征 (0=未抽，1=已抽)
     */
    private Integer isFeatureExtracted;

    /**
     * 已有经验值
     */
    private Long expr;

    /**
     * 未分配的属性点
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

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}