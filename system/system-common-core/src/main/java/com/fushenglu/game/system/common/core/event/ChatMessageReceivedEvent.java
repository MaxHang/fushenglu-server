package com.fushenglu.game.system.common.core.event;

import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * WebSocket 聊天消息已接收事件 (入站：WebSocket -> Service)
 *
 * <p>
 * 在 WebSocket 端点@OnMessage时发布
 * 从客户端接收到一条消息时，会封装一个 ChatMessageDTO并发布。
 * 业务逻辑层将监听此事件以进行处理。
 * </p>
 * @author MaxHang
 */
@Getter
@RequiredArgsConstructor
public class ChatMessageReceivedEvent {
    private final ChatMessageDTO chatMessageDTO;
}
