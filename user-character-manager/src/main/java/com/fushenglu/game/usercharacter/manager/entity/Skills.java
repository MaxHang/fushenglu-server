package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 技能定义表
 * @TableName skills
 */
@TableName(value ="skills")
@Data
public class Skills {
    /**
     * 技能ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 所属技能品质ID
     */
    private Long qualityId;

    /**
     * 所属技能类型ID
     */
    private Long typeId;

    /**
     * 所属频率限制ID
     */
    private Long freqLimitId;

    /**
     * 技能名称
     */
    private String name;

    /**
     * 技能描述
     */
    private String desc1;

    /**
     * 技能描述
     */
    private String desc2;

    /**
     * 法术消耗
     */
    private Integer spConsume;

    /**
     * 可使用次数 (无限：-1；被动：-2)
     */
    private Integer useTime;

    /**
     * 消耗属性ID序列 (格式: id,id)
     */
    private String costAttribIdSeq;

    /**
     * 消耗属性值序列 (格式: val,val)
     */
    private String costAttribValueSeq;

    /**
     * 影响属性ID序列 (格式: id,id)
     */
    private String impactAttribIdSeq;

    /**
     * 影响属性值序列 (格式: val,val)
     */
    private String impactAttribValueSeq;

    /**
     * 释放技能所需道具ID
     */
    private Long propId;

    /**
     * 释放技能所需道具数量
     */
    private Long propCount;

    /**
     * 技能图标文件名或URI
     */
    private String iconUri;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}