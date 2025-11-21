package com.fushenglu.game.component.wobsocket.listener;

import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.constant.WsConstants;
import com.fushenglu.game.system.common.core.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * WebSocket 原始生命周期事件监听器
 *
 * <p><b>文件注释更新:</b></p>
 * <p>
 * 这个监听器是解耦的关键。它作为 Endpoint 和 SessionManager 之间的“异步桥梁”。
 * 它监听由 Endpoint 发出的最原始的连接/断开事件，
 * 然后在<b>独立的异步线程</b>中调用 SessionManager 执行所有与 Redis 交互的状态管理操作，
 * 从而彻底释放 I/O 线程。
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketLifecycleListener {
    private final WebSocketSessionManager sessionManager;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 异步处理 WebSocket 连接建立后的所有状态注册。
     * @param event 连接事件
     */
    @Async
    @EventListener
    public void onWebSocketConnected(WebSocketConnectedEvent event) {
        String userId = event.getUserId();
        String roomId = event.getRoomId();
        log.debug("[WS-Lifecycle] Handling WebSocketConnectedEvent for UserId: {}", userId);

        // 将 session 属性设置移到这里，使用统一的 WsConstants 键名
        event.getSession().getUserProperties().put(WsConstants.ATTR_USER_ID, userId);
        event.getSession().getUserProperties().put(WsConstants.ATTR_ROOM_ID, roomId);
        event.getSession().getUserProperties().put(WsConstants.ATTR_CHARACTER_ID, event.getCharacterId());
        event.getSession().getUserProperties().put(WsConstants.ATTR_LAST_ACTIVE_TIME, System.currentTimeMillis());

        // 调用 SessionManager 执行会话注册和加入房间的 Redis 操作
        sessionManager.onOpen(event.getSession());
        // 在会话注册成功后，立即将用户加入到房间的分布式集合中。
        // 这是实现消息广播和房间隔离的核心步骤。
        sessionManager.joinRoom(roomId, userId);

        log.debug("[WS-Lifecycle] UserId: {} has been added to RoomId: {}'s player set in Redis.", userId, roomId);

        // 发布更高层次的业务事件，通知业务层用户已加入
        UserJoinedRoomEvent joinEvent = new UserJoinedRoomEvent(roomId, userId);
        eventPublisher.publishEvent(joinEvent);
    }

    /**
     * 异步处理 WebSocket 断开后的所有状态清理。
     * @param event 断开事件
     */
    @Async
    @EventListener
    public void onWebSocketDisconnected(WebSocketDisconnectedEvent event) {
        String userId = event.getUserId();
        log.debug("[WS-Lifecycle] Handling WebSocketDisconnectedEvent for UserId: {}", userId);

        // 调用 SessionManager 执行所有复杂的 Redis 清理逻辑
        sessionManager.onClose(event.getSessionId());

        // (可选) 发布更高层次的业务事件，通知业务层用户已离开
//        eventPublisher.publishEvent(new UserLeftRoomEvent(event.getRoomId(), userId));
    }
}
