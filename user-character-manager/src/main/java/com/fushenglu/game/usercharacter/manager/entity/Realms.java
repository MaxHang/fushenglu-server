package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 境界定义表
 * @TableName realms
 */
@TableName(value ="realms")
@Data
public class Realms {
    /**
     * 境界ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 境界名称
     */
    private String name;

    /**
     * 所需等级
     */
    private Integer requiredLevel;
}