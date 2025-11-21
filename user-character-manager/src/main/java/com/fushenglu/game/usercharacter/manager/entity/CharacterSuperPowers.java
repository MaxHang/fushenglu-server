package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 角色神通表
 * @TableName character_super_powers
 */
@TableName(value ="character_super_powers")
@Data
public class CharacterSuperPowers {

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
     * 神通ID
     */
    private Long superPowerId;

    /**
     * 神通等级
     */
    private Integer level;

    /**
     * 学会时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 升级时间 (应用设置)
     */
    private Date updatedAt;
}