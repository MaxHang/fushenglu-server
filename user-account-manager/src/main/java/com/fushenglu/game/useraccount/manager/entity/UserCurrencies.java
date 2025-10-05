package com.fushenglu.game.useraccount.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户货币余额表
 * @TableName user_currencies
 */
@TableName(value ="user_currencies")
@Data
public class UserCurrencies {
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
     * 货币ID
     */
    @TableField(value = "currency_id")
    private Long currencyId;

    /**
     * 当前余额
     */
    @TableField(value = "balance")
    private Long balance;

    /**
     * 首次获得时间 (应用设置)
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 余额变更时间 (应用设置)
     */
    @TableField(value = "updated_at")
    private Date updatedAt;
}