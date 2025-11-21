package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 防具定义表
 * @TableName armors
 */
@TableName(value ="armors")
@Data
public class Armors {
    /**
     * 防具ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 防具名称
     */
    private String name;

    /**
     * 所属物品品质ID
     */
    private Long qualityId;

    /**
     * 所属物品小类ID
     */
    private Long l2TypeId;

    /**
     * 所属防具类型ID
     */
    private Long armorTypeId;

    /**
     * 限定购买货币ID
     */
    private Long currencyId;

    /**
     * 使用条件描述(属性id,value|属性id,value)
     */
    private String condition;

    /**
     * 装备描述1
     */
    private String desc1;

    /**
     * 装备描述2
     */
    private String desc2;

    /**
     * 影响属性ID序列 (格式: id,id)
     */
    private String idSeq;

    /**
     * 影响属性值序列 (格式: val,val)
     */
    private String valueSeq;

    /**
     * 买入价格（0=不可购买）
     */
    private Integer buyPrice;

    /**
     * 卖出价格（0=不可出售）
     */
    private Integer sellPrice;

    /**
     * 耐久/使用次数（-1=无耐久限制，≥1=具体次数）
     */
    private Integer useTime;

    /**
     * 装备图标文件名或URI
     */
    private String iconUri;

    /**
     * 是否可以堆叠 (0:否, 1:是)
     */
    private Integer isStackable;

    /**
     * 堆叠上限
     */
    private Integer stackLimit;

    /**
     * 是否灵魂绑定 (0:否, 1:是)
     */
    private Integer isBind;

    /**
     * 是否可以交易 (0:否, 1:是)
     */
    private Integer isDealable;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    private Date updatedAt;
}