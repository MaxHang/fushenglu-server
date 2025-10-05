package com.fushenglu.game.room.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Builder
public class JoinRoomDTO {
    /** 用户ID */
    private Long userId;

    /** 用户使用的角色id */
    private Long characterId;

    private Long roomId;

    private String password; // 新增密码字段
}
