package com.fushenglu.game.usercharacter.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 六维属性等级奖励配置表
 * @TableName attribute_level_rewards
 */
@TableName(value ="attribute_level_rewards")
@Data
public class AttributeLevelRewards {
    /**
     * 属性等级ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 对应属性ID
     */
    private Long attribId;

    /**
     * 属性等级
     */
    private Integer attribLevel;

    /**
     * 等级奖励描述
     */
    private String reward;

    /**
     * 创建时间
     */
    private Date createdAt;
}