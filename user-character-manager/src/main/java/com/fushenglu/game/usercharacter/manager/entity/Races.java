package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 种族定义表
 * @TableName races
 */
@TableName(value ="races")
@Data
public class Races {
    /**
     * 种族ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 种族名称
     */
    private String name;

    /**
     * 种族描述1
     */
    private String desc1;

    /**
     * 种族描述2
     */
    private String desc2;

    /**
     * 种族技能描述
     */
    private String skill;
}