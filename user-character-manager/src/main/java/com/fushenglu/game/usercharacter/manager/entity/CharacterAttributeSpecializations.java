package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色属性专精点数表
 * @TableName character_attribute_specializations
 */
@TableName(value ="character_attribute_specializations")
@Data
public class CharacterAttributeSpecializations {
    /**
     * 记录ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 用户角色ID
     */
    private Long userCharacterId;

    /**
     * 属性专精定义ID
     */
    private Long attribSpecId;

    /**
     * 专精点数
     */
    private Integer points;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}