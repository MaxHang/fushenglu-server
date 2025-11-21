package com.fushenglu.game.room.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Builder
public class CreateRoomDTO {

    private String name;

    private Long creatorId;

    private Long modId;
}
