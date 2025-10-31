package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Schema(description = "加入房间响应对象")
public class JoinRoomResponse {

    @Schema(description = "WS一次性连接票据", example = "作为query参数传给ws服务器")
    private String ticket;
}
