package com.fushenglu.game.room.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Builder
public class CreateRoomDTO {

    private String roomName;

    private Long creatorId;
}
