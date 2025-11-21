package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 人物传记-修炼契机表
 * @TableName biography_chances
 */
@TableName(value ="biography_chances")
@Data
public class BiographyChances {
    /**
     * 修炼契机ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 修炼契机描述
     */
    private String desc;
}