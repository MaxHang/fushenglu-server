package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色属性点数表
 * @TableName character_attributes
 */
@TableName(value ="character_attributes")
@Data
public class CharacterAttributes {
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
     * 属性定义ID
     */
    private Long attribId;

    /**
     * 属性加点
     */
    private Integer points;

    /**
     * 等级
     */
    private Integer level;

    /**
     * 初始值
     */
    private Integer initialPoints;

    /**
     * 最大值
     */
    private Integer maxPoints;

    /**
     * 最小值
     */
    private Integer minPoints;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}