package com.fushenglu.game.useraccount.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户表
 * @TableName users
 */
@TableName(value ="users")
@Data
public class Users {
    /**
     * 用户唯一ID (应用生成)
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 昵称, 可从微信同步或自动生成
     */
    @TableField(value = "nickname")
    private String nickname;

    /**
     * 头像链接, 可从微信同步
     */
    @TableField(value = "avatar_url")
    private String avatarUrl;

    /**
     * 个性签名
     */
    @TableField(value = "signature")
    private String signature;

    /**
     * 性别 (0:未知, 1:男, 2:女)
     */
    @TableField(value = "gender")
    private Integer gender;

    /**
     * VIP等级
     */
    @TableField(value = "vip_level")
    private Integer vipLevel;

    /**
     * 用户角色（admin/gm/user）
     */
    @TableField(value = "role")
    private Integer role;

    /**
     * 用户名登录方式
     */
    @TableField(value = "username")
    private String username;

    /**
     * 加密后的密码(含盐值)
     */
    @TableField(value = "password_hash")
    private String passwordHash;

    /**
     * 手机号登录方式
     */
    @TableField(value = "phone_number")
    private String phoneNumber;

    /**
     * 微信UnionID, 跨应用唯一标识
     */
    @TableField(value = "wechat_unionid")
    private String wechatUnionid;

    /**
     * 账户状态 (0:正常, 1:禁用)
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 创建时间 (应用设置)
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 更新时间 (应用设置)
     */
    @TableField(value = "updated_at")
    private Date updatedAt;
}