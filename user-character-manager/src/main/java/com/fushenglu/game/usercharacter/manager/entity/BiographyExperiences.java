package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 人物传记-成长经历表
 * @TableName biography_experiences
 */
@TableName(value ="biography_experiences")
@Data
public class BiographyExperiences {
    /**
     * 成长经历ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 成长经历描述
     */
    private String desc;
}