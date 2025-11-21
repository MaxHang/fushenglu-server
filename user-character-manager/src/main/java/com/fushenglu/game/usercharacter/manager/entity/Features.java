package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 特征定义表
 * @TableName features
 */
@TableName(value ="features")
@Data
public class Features {
    /**
     * 特征ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 特征名称
     */
    private String name;

    /**
     * 特征描述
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
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}