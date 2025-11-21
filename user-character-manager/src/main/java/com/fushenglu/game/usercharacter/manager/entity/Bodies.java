package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 体型定义表
 * @TableName bodies
 */
@TableName(value ="bodies")
@Data
public class Bodies {
    /**
     * 体型ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 体型名称
     */
    private String name;
}