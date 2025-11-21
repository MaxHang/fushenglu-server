package com.fushenglu.game.room.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Builder
public class WebSocketTicketDTO {
    private String ticket; // 一次性令牌
    private Long roomId;
    private Long userId;
    private Long characterId;
}
