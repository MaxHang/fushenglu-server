package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author MaxHang
 */
@Schema(description = "WebSocket消息请求对象, 这里只是用于生成swagger文档, 实际请求参数在ws连接的query参数中")
@Data
public class WsMessageRequest {
    @Schema(description = "消息内容", example = "Hello, World!")
    private String content;

    @Schema(description = "接收者ID", example = "xxxxxx, 如果是公屏就是0")
    private String receiverUserId;
}
