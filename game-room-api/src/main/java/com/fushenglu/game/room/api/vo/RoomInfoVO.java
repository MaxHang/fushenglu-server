package com.fushenglu.game.room.api.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Data
@Builder
public class RoomInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1746668609228585327L;

    private Long roomId; // 注意：在Service层，我们通常使用业务ID，可能是Long或String
    private String roomCode; // 房间邀请码
    private String roomName;
    private Long creatorId;
    private String status;
    private Integer currentPlayerCount;
}
