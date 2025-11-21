package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色劫数表
 * @TableName character_disasters
 */
@TableName(value ="character_disasters")
@Data
public class CharacterDisasters {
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
     * 劫数ID
     */
    private Long disasterId;

    /**
     * 遭遇时间 (应用设置)
     */
    private Date createdAt;
}