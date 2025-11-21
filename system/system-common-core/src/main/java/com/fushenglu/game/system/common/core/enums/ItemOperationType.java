package com.fushenglu.game.system.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物品操作类型枚举
 *
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum ItemOperationType {

    /**
     * 添加
     */
    ADD(1, "添加"),

    /**
     * 减少
     */
    REDUCE(2, "减少"),

    /**
     * 使用
     */
    USE(3, "使用"),

    /**
     * 赠送
     */
    GIFT(4, "赠送");

    private final Integer code;
    private final String description;

    public static ItemOperationType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ItemOperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

