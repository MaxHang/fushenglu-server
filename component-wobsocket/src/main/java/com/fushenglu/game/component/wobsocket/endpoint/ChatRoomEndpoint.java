package com.fushenglu.game.component.wobsocket.endpoint;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.component.wobsocket.config.WebSocketConfig;
import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.constant.Constants;
import com.fushenglu.game.system.common.core.constant.WsConstants;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.ChatMessageReceivedEvent;
import com.fushenglu.game.system.common.core.event.WebSocketConnectedEvent;
import com.fushenglu.game.system.common.core.event.WebSocketDisconnectedEvent;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 游戏聊天室 WebSocket 端点(终极解耦版)
 *
 * <p><b>2025.10.5文件注释更新:</b></p>
 * <p>
 * 此版本的 Endpoint 职责被进一步削减，达到了极致的解耦。
 * 它不再直接调用任何 Service 或 Manager，而是作为纯粹的“网络事件转换器”，
 * 将底层的 WebSocket 生命周期事件 (@OnOpen, @OnClose) 转换为 Spring 应用事件，
 * 并发布到事件总线。
 * </p>
 * <p>
 * 唯一的例外是在 @OnOpen 中对 Ticket 的同步验证，这是一个必要的、快速失败的安全门禁。
 * 所有后续的、可能阻塞的 Redis 操作都已移出 I/O 线程。
 * </p>
 *
 * <p><b>初版文件注释:</b>
 * 这是 WebSocket 通信的网关，严格遵循事件驱动和依赖倒置原则。
 * </p>
 *
 * <p><b>核心职责:</b></p>
 * <ul>
 *   <li><b>连接验证 (OnOpen):</b> 验证客户端提供的一次性票据 (ticket)，失败则拒绝连接。</li>
 *   <li><b>会话管理:</b> 调用 WebSocketSessionManager 注册和注销会话。</li>
 *   <li><b>消息接收与转发 (OnMessage):</b> 接收客户端消息，封装成事件 {@link ChatMessageReceivedEvent} 并发布，交由业务层处理。</li>
 *   <li><b>心跳响应:</b> 响应客户端的 "ping" 请求，维持连接活跃。</li>
 *   <li><b>异常处理 (OnError/OnClose):</b> 记录错误并确保资源被正确清理。</li>
 * </ul>
 *
 * <p><b>设计原则:</b></p>
 * <ul>
 *   <li><b>无业务逻辑:</b> 本类不包含任何游戏或业务相关的判断，只做消息的“守门员”和“邮差”。</li>
 *   <li><b>高安全性:</b> 通过一次性票据模式，确保只有经过HTTP层授权的用户才能建立连接。</li>
 * </ul>
 * @author MaxHang
 */
@Slf4j
@Component
// 关键：通过 `configurator` 属性，告诉 WebSocket 容器使用我们自定义的 WebSocketConfig
// 来创建这个端点的实例。
@ServerEndpoint(value = "/ws/chat", configurator = WebSocketConfig.class)
public class ChatRoomEndpoint {
    // 通过静态注入的方式获取Spring管理的Bean (由WebSocketConfig完成注入)
    private static ApplicationEventPublisher eventPublisher;
    private static RedisCache redisCache;

    public static void setRedisCache(RedisCache cache) {
        if(ChatRoomEndpoint.redisCache == null) {
            redisCache = cache;
        }
    }

    /**
     * 提供一个公共的静态方法，供 WebSocketConfig 调用以注入依赖。
     *
     * @param publisher ApplicationContext 中的 ApplicationEventPublisher Bean
     */
    public static void setEventPublisher(ApplicationEventPublisher publisher) {
        if (ChatRoomEndpoint.eventPublisher == null) {
            ChatRoomEndpoint.eventPublisher = publisher;
        }
    }

    // ==========================================================

    /**
     * 当一个新的 WebSocket 连接建立时被调用。
     * 此方法是连接的“安检口”，负责验证 ticket 的合法性。
     *
     * @param session 新建立的 WebSocket Session
     * @throws IOException 如果关闭连接时发生IO错误
     */
    @OnOpen
    public void onOpen(Session session) throws IOException {
        String ticket = getQueryParam(session, Constants.QUERY_PARAM_TICKET);
        if (StringUtils.isBlank(ticket)) {
            log.warn("[WebSocket] Connection attempt without ticket. SessionId: {}. Closing session.", session.getId());
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Ticket is required."));
            return;
        }
        log.debug("[WebSocket] onOpen - Received ticket: {}", ticket);

        String ticketKey = RedisKeyEnum.WS_TICKET.format(ticket);
        Map<String, String> ticketData = redisCache.hGetAll(ticketKey);

        if (ticketData.isEmpty()) {
            log.warn("[WebSocket] Invalid or expired ticket received: {}. Closing session.", ticket);
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid or expired ticket."));
            return;
        }

        if (!redisCache.delete(ticketKey)) {
            log.error("[WebSocket] CRITICAL: Failed to delete ticket: {}. Potential replay attack. Closing session.", ticket);
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Ticket cleanup failed."));
            return;
        }

        String userId = ticketData.get(Constants.TICKET_FIELD_USER_ID);
        String roomId = ticketData.get(Constants.TICKET_FIELD_ROOM_ID);
        String characterId = ticketData.get(Constants.TICKET_FIELD_CHARACTER_ID);

        log.info("[WebSocket] Connection opened and authenticated successfully. SessionId: {}, UserId: {}, characterId: {}, RoomId: {}", session.getId(), userId, characterId, roomId);

        eventPublisher.publishEvent(new WebSocketConnectedEvent(session, userId, characterId, roomId));
    }

    /**
     * 当从客户端接收到消息时被调用。
     * <p>每次收到消息都应该先更新活跃时间戳</>
     *
     * @param message 客户端发送的消息内容
     * @param session 发送消息的 Session
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        String userId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_USER_ID));
        String roomId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_ROOM_ID));
        String characterId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_CHARACTER_ID));
        session.getUserProperties().put(WsConstants.ATTR_LAST_ACTIVE_TIME, System.currentTimeMillis());

        if (userId == null || roomId == null) {
            log.warn("[WebSocket] Received message from an unauthenticated session: {}. Closing.", session.getId());
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Session not authenticated."));
            } catch (IOException e) { /* ignore */ }
            return;
        }

        log.debug("[WebSocket] Message received. RoomId: {}, UserId: {}, Message: {}", roomId, userId, message);

        if (WsConstants.HEARTBEAT_PING.equalsIgnoreCase(message)) {
            try {
                session.getBasicRemote().sendText(WsConstants.HEARTBEAT_PONG);
                log.debug("[WebSocket] Responded pong to UserId: {}", userId);
            } catch (IOException e) {
                log.warn("[WebSocket] Failed to send pong to UserId: {}", userId, e);
            }
            return;
        }

        try {
            Map<String, Object> messagePayload = JSON.parseObject(message, Map.class);
            String receiverUserId = (String) messagePayload.get(WsConstants.FIELD_RECEIVER_USER_ID);
            String content = (String) messagePayload.get(WsConstants.FIELD_CONTENT);

            if (content == null || content.trim().isEmpty()) {
                log.warn("[WebSocket] Empty content from UserId: {}", userId);
                return;
            }

            // 1. 正向定义“是否为广播消息”（替代否定的 isNotBroadcast），更直观
            boolean hasValidReceiver = !StringUtils.isBlank(receiverUserId);
            boolean isBroadcastTarget = Objects.equals(receiverUserId, WsConstants.BROADCAST_USER_ID);

            // 2. 私有消息 = 有有效接收人 + 不是广播目标（逻辑不变，但语义更顺）
            boolean isPrivate = hasValidReceiver && !isBroadcastTarget;

            // 3. 非私有消息 → 统一设为广播ID（逻辑不变，注释说明意图）
            if (!isPrivate) {
                // 非私有消息（无接收人/接收人是广播ID），统一路由到广播通道
                receiverUserId = WsConstants.BROADCAST_USER_ID;
            }

            log.debug("[WebSocket] Publishing ChatMessageReceivedEvent for RoomId: {}, isPrivate: {}, receiverUserId: {}",
                    roomId, isPrivate, receiverUserId);
            eventPublisher.publishEvent(new ChatMessageReceivedEvent(roomId, userId, content, isPrivate, receiverUserId));
        } catch (Exception e) {
            log.warn("[WebSocket] Failed to parse message from UserId: {}. Message: {}", userId, message, e);
        }

    }

    /**
     * 当一个 WebSocket 连接关闭时被调用。
     *
     * @param session     关闭的 Session
     * @param closeReason 关闭的原因
     */
    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        String userId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_USER_ID));
        String roomId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_ROOM_ID));
        String sessionId = session.getId();

        log.info("[WebSocket] Connection closed. SessionId: {}. Reason: {} - {}", sessionId, closeReason.getCloseCode(), closeReason.getReasonPhrase());

        // 如果用户已成功加入一个房间，则发布一个“用户已断开连接”事件
        if (userId != null && roomId != null) {
            log.debug("[WebSocket] Publishing WebSocketDisconnectedEvent for UserId: {}, RoomId: {}", userId, roomId);
            eventPublisher.publishEvent(new WebSocketDisconnectedEvent(sessionId, roomId, userId));
        } else {
            // 如果 session 属性中没有信息，说明 onOpen 可能未成功完成，
            // 此时也需要尝试用 sessionId 进行一次基本的清理
            log.warn("[WebSocket] Closing a session ({}) that may not have been fully initialized. Publishing disconnect event with sessionId only.", sessionId);
            // 即使 userId 和 roomId 为 null，也发布事件，让监听器尝试基于 sessionId 清理
            eventPublisher.publishEvent(new WebSocketDisconnectedEvent(sessionId, null, null));
        }
    }

    /**
     * 当通信过程中发生错误时被调用。
     *
     * @param session   发生错误的 Session
     * @param throwable 抛出的异常
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("[WebSocket] Error occurred for SessionId: {}", session.getId(), throwable);
        // 发生错误时，通常也需要确保连接被关闭，资源被清理
        try {
            if (session.isOpen()) {
                session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, throwable.getMessage()));
            }
        } catch (IOException e) {
            log.error("[WebSocket] Error while closing session on error: {}", session.getId(), e);
        }
    }

    /**
     * 辅助方法，用于从 WebSocket 请求的查询字符串中安全地解析参数。
     *
     * @param session   WebSocket Session
     * @param paramName 要获取的参数名
     * @return 参数值，如果不存在则返回 null
     */
    private String getQueryParam(Session session, String paramName) {
        Map<String, List<String>> params = session.getRequestParameterMap();
        if (params.containsKey(paramName) && !params.get(paramName).isEmpty()) {
            return params.get(paramName).get(0);
        }
        return null;
    }
}
