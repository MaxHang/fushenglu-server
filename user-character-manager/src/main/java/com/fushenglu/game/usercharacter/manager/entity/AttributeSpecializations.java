package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 专精定义表
 * @TableName attribute_specializations
 */
@TableName(value ="attribute_specializations")
@Data
public class AttributeSpecializations {
    /**
     * 能力ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 所属属性ID
     */
    private Long attribId;

    /**
     * 能力名称
     */
    private String name;

    /**
     * 能力描述
     */
    private String desc;

    /**
     * 能力最大值
     */
    private Integer maxValue;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}