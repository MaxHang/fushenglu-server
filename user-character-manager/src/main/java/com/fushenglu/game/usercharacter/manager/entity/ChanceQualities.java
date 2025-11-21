package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 机缘品质定义表
 * @TableName chance_qualities
 */
@TableName(value ="chance_qualities")
@Data
public class ChanceQualities {
    /**
     * 机缘品质ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 机缘品质名称
     */
    private String name;

    /**
     * 边框资源文件名或URI
     */
    private String frameAssetUri;
}