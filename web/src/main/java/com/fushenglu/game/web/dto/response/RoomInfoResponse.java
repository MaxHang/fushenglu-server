package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Schema(description = "房间信息响应参数")
@Data
@Builder
public class RoomInfoResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -1861403941940481086L;

    @Schema(description = "房间的唯一业务ID", example = "1234567890")
    private String roomId;

    @Schema(description = "用于邀请玩家的6位短码", example = "A7B2C6")
    private String roomCode;

    @Schema(description = "房间名称", example = "一起来玩狼人杀吧")
    private String roomName;

    @Schema(description = "房主的用户ID", example = "1001")
    private String creatorId;

    @Schema(description = "房间当前状态", example = "WAITING", allowableValues = {"WAITING", "PLAYING", "ENDED"})
    private String status;

    @Schema(description = "房间当前玩家数量", example = "1")
    private Integer currentPlayerCount;

}
