package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author MaxHang
 */
@Schema(description = "房间信息响应参数")
@Data
@Builder
public class RoomInfoResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -1861403941940481086L;

    @Schema(description = "房间ID", example = "1234567890")
    private String id;

    @Schema(description = "模组ID", example = "1")
    private Long modId;

    @Schema(description = "房间号，用于邀请玩家的6位短码", example = "A7B2C6")
    private String roomCode;

    @Schema(description = "房间名称", example = "一起来玩狼人杀吧")
    private String name;

    @Schema(description = "房主的用户ID", example = "1001")
    private String creatorId;

    @Schema(description = "房间当前状态: 1-游戏准备中 2-游戏进行中 3-游戏结束", example = "1", allowableValues = {"1", "2", "3"})
    private Integer status;

    @Schema(description = "房间当前玩家数量", example = "1")
    private Integer currentPlayerCount;

    @Schema(description = "房间玩家列表", example = "8")
    private List<RoomCharacterResponse> characterSeq;
}
