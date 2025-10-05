package com.fushenglu.game.useraccount.manager.entity;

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
    @TableId(value = "id")
    private Long id;

    /**
     * 所属用户ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 角色名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 外貌
     */
    @TableField(value = "appearance")
    private String appearance;

    /**
     * 身世
     */
    @TableField(value = "background")
    private String background;

    /**
     * 
     */
    @TableField(value = "level")
    private Integer level;

    /**
     * 
     */
    @TableField(value = "experience")
    private Long experience;

    /**
     * 
     */
    @TableField(value = "unallocated_attribute_points")
    private Integer unallocatedAttributePoints;

    /**
     * 
     */
    @TableField(value = "unallocated_skill_points")
    private Integer unallocatedSkillPoints;

    /**
     * 创建时间 (应用设置)
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    @TableField(value = "updated_at")
    private Date updatedAt;
}