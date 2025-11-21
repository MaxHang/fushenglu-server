package com.fushenglu.game.system.common.core.event;

import jakarta.websocket.Session;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * WebSocket 原始连接已建立事件 (内部通知：WebSocket -> WebSocket)
 *
 * <p>这是一个普通的 POJO 事件。
 * 在 @OnOpen 验证通过后立即发布，用于触发异步的会话注册和状态更新。
 * </p>
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public class WebSocketConnectedEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = -8568020781560557286L;

    private final transient Session session; // transient 避免序列化问题

    private final String userId;

    private final String characterId;

    private final String roomId;
}
