package com.fushenglu.game.usercharacter.api.enums;

import lombok.Getter;

/**
 * 子资源操作动作枚举
 * @author MaxHang
 */
@Getter
public enum SubResourceAction {
    /**
     * 增加
     */
    ADD(1, "增加"),

    /**
     * 减少
     */
    SUBTRACT(2, "减少"),

    /**
     * 替换/设置
     */
    UPDATE(3, "替换"),

    /**
     * 赠送
     */
    GIVE(4, "赠送");

    private final Integer code;
    private final String description;

    SubResourceAction(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     */
    public static SubResourceAction fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SubResourceAction action : values()) {
            if (action.getCode().equals(code)) {
                return action;
            }
        }
        throw new IllegalArgumentException("未知的操作动作: " + code);
    }
}

