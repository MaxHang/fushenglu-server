package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色机缘表
 * @TableName character_chances
 */
@TableName(value ="character_chances")
@Data
public class CharacterChances {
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
     * 机缘ID
     */
    private Long chanceId;

    /**
     * 获得时间 (应用设置)
     */
    private Date createdAt;
}