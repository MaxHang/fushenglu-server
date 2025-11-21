package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 技能类型定义表
 * @TableName skill_types
 */
@TableName(value ="skill_types")
@Data
public class SkillTypes {
    /**
     * 技能类型ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 技能类型
     */
    private String name;

    /**
     * 达成条件
     */
    private Integer unlockCondition;

    /**
     * 关联职业名称
     */
    private String careerName;
}