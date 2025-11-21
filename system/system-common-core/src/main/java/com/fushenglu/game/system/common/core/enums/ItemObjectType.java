package com.fushenglu.game.system.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物品种类枚举
 *
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum ItemObjectType {

    /**
     * 技能
     */
    SKILL(1, "技能"),

    /**
     * 道具
     */
    ITEM(2, "道具"),

    /**
     * 货币
     */
    CURRENCY(3, "货币"),

    /**
     * 特征
     */
    FEATURE(4, "特征"),

    /**
     * 神通
     */
    DIVINE_POWER(5, "神通"),

    /**
     * 劫数
     */
    DISASTER(6, "劫数"),

    /**
     * 功法
     */
    CULTIVATION_METHOD(7, "功法");

    private final Integer code;
    private final String description;

    public static ItemObjectType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ItemObjectType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}

