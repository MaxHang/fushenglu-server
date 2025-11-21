package com.fushenglu.game.room.api.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author MaxHang
 */
@Data
@Builder
public class RoomInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1746668609228585327L;

    private Long id;
    private Long modId;
    private String roomCode; // 房间邀请码
    private String name;
    private Long creatorId;
    private Integer status;
    private Integer currentPlayerCount;
    
    /**
     * 房间内玩家列表（仅在获取详细信息时返回）
     */
    private List<RoomPlayerVO> players;
}
