package com.fushenglu.game.useraccount.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum UserGenderEnums {
    UNKNOWN(0, "未知"),
    MALE(1, "男"),
    FEMALE(2, "女");

    private final Integer code;

    private  final String desc;
}
