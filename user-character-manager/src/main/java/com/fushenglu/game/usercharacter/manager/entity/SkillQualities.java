package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 技能品质定义表
 * @TableName skill_qualities
 */
@TableName(value ="skill_qualities")
@Data
public class SkillQualities {
    /**
     * 技能品质ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 技能品质名称
     */
    private String name;
}