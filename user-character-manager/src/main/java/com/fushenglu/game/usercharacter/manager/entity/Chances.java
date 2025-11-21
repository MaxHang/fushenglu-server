package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 机缘定义表
 * @TableName chances
 */
@TableName(value ="chances")
@Data
public class Chances {
    /**
     * 机缘ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 所属机缘品质ID
     */
    private Long qualityId;

    /**
     * 机缘名称
     */
    private String name;

    /**
     * 机缘描述
     */
    private String desc;

    /**
     * 影响属性ID序列 (格式: id,id)
     */
    private String idSeq;

    /**
     * 影响属性值序列 (格式: val,val)
     */
    private String valueSeq;

    /**
     * 是否提醒GM (0:否, 1:是)
     */
    private Integer remindGm;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}