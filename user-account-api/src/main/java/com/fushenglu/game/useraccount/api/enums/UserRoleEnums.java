package com.fushenglu.game.useraccount.api.enums;

import com.fushenglu.game.common.core.base.Constants;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum UserRoleEnums {
    /**
     * 普通用户
     */
    USER(1, Constants.ROLE_USER),
    /**
     * gm
     */
    GM(2, Constants.ROLE_GM),
    /**
     * 管理员
     */
    ADMIN(3, Constants.ROLE_ADMIN),
    /**
     * 超级管理员
     */
    SUPER_ADMIN(4, Constants.ROLE_SUPER_ADMIN);

    /**
     * 根据code获取描述
     */
    public static String getDescByCode(Integer code) {
        for (UserRoleEnums role : UserRoleEnums.values()) {
            if (role.getCode().equals(code)) {
                return role.getDesc();
            }
        }
        return null;
    }

    private final Integer code;
    private final String desc;
}
