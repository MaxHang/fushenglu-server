package com.fushenglu.game.useraccount.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

/**
 * 手机号更新 DTO
 */
@Data
public class UserPhoneUpdateDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 新的手机号 */
    private String phoneNumber;
}

