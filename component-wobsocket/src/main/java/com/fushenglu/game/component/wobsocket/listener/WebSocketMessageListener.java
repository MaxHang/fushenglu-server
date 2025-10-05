package com.fushenglu.game.component.wobsocket.listener;

import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.event.BroadcastToRoomEvent;
import com.fushenglu.game.system.common.core.event.DisconnectUserEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * WebSocket 消息出站事件监听器
 *
 * <p>
 * 这个监听器是 Service -> WebSocket 方向的唯一通信渠道。
 * 它监听所有业务层发出的、需要通过 WebSocket 推送给客户端的“指令”事件，
 * 如广播消息、强制踢人等，并调用 SessionManager 执行。
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketMessageListener {

    private final WebSocketSessionManager sessionManager;

    /**
     * 处理向房间广播消息的事件。
     * 这是从 Service 到 WebSocket 的单向通信，完全解耦。
     * @param event 广播事件实例
     */
    @EventListener
    public void handleBroadcastToRoom(BroadcastToRoomEvent event) {
        log.debug("[WS-MessageListener] Handling BroadcastToRoomEvent. RoomId: {}, Message: {}", event.getRoomId(), event.getMessage());
        // 关键节点：调用会话管理器执行广播
        sessionManager.broadcastToRoom(event.getRoomId(), event.getMessage());
    }

    /**
     * 【新增】监听并处理断开用户连接的事件。
     */
    @EventListener
    public void handleDisconnectUser(DisconnectUserEvent event) {
        log.debug("[WS-MessageListener] Handling DisconnectUserEvent for UserId: {}", event.getUserId());
        sessionManager.closeSessionForUser(event.getUserId(), event.getReason());
    }
}
