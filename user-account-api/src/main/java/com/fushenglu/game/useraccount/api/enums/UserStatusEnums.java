package com.fushenglu.game.useraccount.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum UserStatusEnums {

    ACTIVE(1, "正常"),
    INACTIVE(0, "被禁用");

    private final Integer code;

    private final String description;
}
