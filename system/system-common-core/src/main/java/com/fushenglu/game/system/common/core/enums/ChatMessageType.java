package com.fushenglu.game.system.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 聊天消息类型枚举
 *
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum ChatMessageType {

    /**
     * 修改属性
     */
    ATTRIBUTE_CHANGE(0, "修改属性"),

    /**
     * 操作物品
     */
    ITEM_OPERATION(1, "操作物品"),

    /**
     * 聊天
     */
    CHAT(2, "聊天");

    private final Integer code;
    private final String description;

    public static ChatMessageType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ChatMessageType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

