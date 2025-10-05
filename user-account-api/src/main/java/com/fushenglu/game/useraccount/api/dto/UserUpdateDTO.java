package com.fushenglu.game.useraccount.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

/**
 * 用户信息更新 DTO
 */
@Data
public class UserUpdateDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 昵称 */
    private String nickname;

    /** 头像链接 */
    private String avatarUrl;

    /** 个性签名 */
    private String signature;

    /** 性别 (0:未知, 1:男, 2:女) */
    private Integer gender;
}

