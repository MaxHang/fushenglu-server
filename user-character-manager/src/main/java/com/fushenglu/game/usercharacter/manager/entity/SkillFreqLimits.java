package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 技能频率限制定义表
 * @TableName skill_freq_limits
 */
@TableName(value ="skill_freq_limits")
@Data
public class SkillFreqLimits {
    /**
     * 频率限制ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 限制描述
     */
    private String desc;
}