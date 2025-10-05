package com.fushenglu.game.system.common.core.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 向房间广播消息事件 (出站：Service-> WebSocket)
 *
 * <p>这是一个普通的 POJO 事件。
 * 当业务逻辑需要向指定房间的所有在线用户发送消息时，应发布此事件。
 * WebSocket 组件将监听此事件并执行实际的发送操作。
 * </p>
 * @author MaxHang
 */
@Getter
@RequiredArgsConstructor
public class BroadcastToRoomEvent {
    /** 目标房间ID */
    private final String roomId;

    /** 要发送的消息内容 (通常是序列化后的JSON字符串) */
    private final String message;
}
