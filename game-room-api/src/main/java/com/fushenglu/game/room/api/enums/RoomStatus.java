package com.fushenglu.game.room.api.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public enum RoomStatus {

    PREPARING(1, "准备中"),
    IN_GAME(2, "游戏中"),
    ENDED(3, "已结束");

    private final Integer code;
    private final String description;

}
