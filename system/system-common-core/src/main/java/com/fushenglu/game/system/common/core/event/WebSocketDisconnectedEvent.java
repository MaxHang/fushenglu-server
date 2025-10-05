package com.fushenglu.game.system.common.core.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * WebSocket 已断开连接事件 (内部通知：WebSocket -> WebSocket)
 *
 * <p>这是一个普通的 POJO 事件。
 * 这是一个普通的 POJO 事件。当 WebSocket 端点的 @OnClose 被触发时发布。
 * 它只包含可以安全地进行异步和跨进程传递的标识符（ID），
 * 绝不包含 Session 对象本身。
 * </p>
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public class WebSocketDisconnectedEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 7878499526272522639L;

    /** 已关闭连接的 Session ID */
    private final String sessionId;

    /** 连接关联的房间 ID */
    private final String roomId;

    /** 连接关联的用户 ID */
    private final String userId;
}
