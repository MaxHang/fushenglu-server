package com.fushenglu.game.useraccount.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

/**
 * VIP 等级更新 DTO
 */
@Data
public class UserVipUpdateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 601974267863223828L;

    /** 用户ID */
    private Long id;

    /** 新的 VIP 等级 */
    private Integer vipLevel;
}

