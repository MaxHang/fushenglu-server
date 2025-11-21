package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 防具类型定义表
 * @TableName armor_types
 */
@TableName(value ="armor_types")
@Data
public class ArmorTypes {
    /**
     * 防具类型ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 类型名称
     */
    private String name;
}