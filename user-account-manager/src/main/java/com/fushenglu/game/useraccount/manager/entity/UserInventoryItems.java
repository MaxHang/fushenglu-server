package com.fushenglu.game.useraccount.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户仓库道具表
 * @TableName user_inventory_items
 */
@TableName(value ="user_inventory_items")
@Data
public class UserInventoryItems {
    /**
     * 记录ID (应用生成)
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 所属用户ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 道具ID
     */
    @TableField(value = "item_id")
    private Long itemId;

    /**
     * 持有数量
     */
    @TableField(value = "count")
    private Integer count;

    /**
     * 首次获得时间 (应用设置)
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 数量变更时间 (应用设置)
     */
    @TableField(value = "updated_at")
    private Date updatedAt;
}