package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 人物传记-出身表
 * @TableName biography_births
 */
@TableName(value ="biography_births")
@Data
public class BiographyBirths {
    /**
     * 出身ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 出身描述
     */
    private String desc;
}