package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 属性定义表
 * @TableName attributes
 */
@TableName(value ="attributes")
@Data
public class Attributes {
    /**
     * 属性ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 属性名称
     */
    private String name;

    /**
     * 属性描述
     */
    private String desc;

    /**
     * 属性最大值
     */
    private Integer maxValue;
}