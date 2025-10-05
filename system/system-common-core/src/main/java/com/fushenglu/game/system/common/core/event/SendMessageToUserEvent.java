package com.fushenglu.game.system.common.core.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 向单个用户发送消息事件 (出站指令：Service -> WebSocket)
 *
 * 当业务逻辑需要向指定用户发送私聊或系统通知时，发布此事件。
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public class SendMessageToUserEvent {
    /** 目标房间ID */
    private final Long receiverUserId;

    /** 要发送的消息内容 (通常是序列化后的JSON字符串) */
    private final String message;
}
