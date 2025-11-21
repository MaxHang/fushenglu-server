package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色称号表
 * @TableName character_titles
 */
@TableName(value ="character_titles")
@Data
public class CharacterTitles {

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
     * 称号名称
     */
    private String name;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;

}