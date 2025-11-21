package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 神通定义表
 * @TableName super_powers
 */
@TableName(value ="super_powers")
@Data
public class SuperPowers {
    /**
     * 神通ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 神通名称
     */
    private String name;

    /**
     * 神通描述
     */
    private String desc;

    /**
     * 升级描述1
     */
    private String upgradeDesc1;

    /**
     * 升级描述2
     */
    private String upgradeDesc2;

    /**
     * 升级描述3
     */
    private String upgradeDesc3;

    /**
     * 影响属性ID序列 (格式: id,id)
     */
    private String idSeq;

    /**
     * 影响属性值序列 (格式: val,val)
     */
    private String valueSeq;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}