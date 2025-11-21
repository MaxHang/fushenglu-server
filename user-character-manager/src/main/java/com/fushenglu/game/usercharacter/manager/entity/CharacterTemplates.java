package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色模板表 (供用户参考)
 * @TableName character_templates
 */
@TableName(value ="character_templates")
@Data
public class CharacterTemplates {
    /**
     * 角色模板ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 模板名称 (如: 侦探, 医生)
     */
    private String name;

    /**
     * 模板背景故事
     */
    private String description;

    /**
     * 模板图标URL
     */
    private String iconUrl;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}