package com.fushenglu.game.room.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 房间内玩家信息 VO
 *
 * @author MaxHang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomPlayerVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 5663819943394335373L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色ID（GM可能为null）
     */
    private Long characterId;

    /**
     * 角色名称
     */
    private String characterName;

    /**
     * 是否是房主
     */
    private Boolean isCreator;
}

