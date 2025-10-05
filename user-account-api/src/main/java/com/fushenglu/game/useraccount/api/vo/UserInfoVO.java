package com.fushenglu.game.useraccount.api.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author MaxHang
 */
@Data
public class UserInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 3859475189273247079L;

    /**
     * 用户唯一ID (应用生成)
     */
    private Long id;

    /**
     * 昵称, 可从微信同步或自动生成
     */
    private String nickname;

    /**
     * 头像链接, 可从微信同步
     */
    private String avatarUrl;

    /**
     * 个性签名
     */
    private String signature;

    /**
     * 性别 (0:未知, 1:男, 2:女)
     */
    private Integer gender;

    /**
     * VIP等级
     */
    private Integer vipLevel;

    /**
     * 用户角色（admin/gm/user）
     */
    private Integer role;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 账户状态 (0:正常, 1:禁用)
     */
    private Integer status;

}
