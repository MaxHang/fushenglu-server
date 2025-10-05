package com.fushenglu.game.useraccount.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Data
public class UserRegisterDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = -2610786334044332183L;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 二次确认密码
     */
    private String checkPassword;

    /**
     * 邮箱
     */
    private Integer role;
}
