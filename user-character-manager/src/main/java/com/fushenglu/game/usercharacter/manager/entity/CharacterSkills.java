package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色已学会的技能表
 * @TableName character_skills
 */
@TableName(value ="character_skills")
@Data
public class CharacterSkills {
    /**
     * 记录ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 用户角色实例ID
     */
    private Long userCharacterId;

    /**
     * 技能定义ID
     */
    private Long skillId;

    /**
     * 技能等级
     */
    private Integer level;

    /**
     * 学会技能时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 技能升级时间 (应用设置)
     */
    private Date updatedAt;
}