package com.fushenglu.game.system.common.core.event;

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
    /**
     * 房间ID
     */
    private final String roomId;

    /**
     * 发送者用户ID
     */
    private final String senderUserId;

    /**
     * 原始消息字符串（ChatMsg JSON）
     */
    private final String messageJson;

    /**
     * 是否是私聊消息
     */
    private final boolean isPrivate;

    /**
     * 接收者Id
     */
    private final String receiverUserId;
}
