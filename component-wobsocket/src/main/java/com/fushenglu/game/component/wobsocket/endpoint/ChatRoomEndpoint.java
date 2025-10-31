package com.fushenglu.game.component.wobsocket.endpoint;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.component.wobsocket.config.WebSocketConfig;
import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.ChatMessageReceivedEvent;
import com.fushenglu.game.system.common.core.event.WebSocketDisconnectedEvent;
import com.fushenglu.game.system.common.core.event.WebSocketConnectedEvent;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
    @Deprecated
    private static WebSocketSessionManager sessionManager;

    private static ApplicationEventPublisher eventPublisher;
    private static RedisCache redisCache;

    /**
     * 【关键】提供一个公共的静态方法，供 WebSocketConfig 调用以注入依赖。
     * 这个方法会在每次创建新的端点实例时被调用，确保所有实例都能访问到
     * Spring 管理的单例 Bean。
     *
     * @deprecated 由于不推荐在回调中阻塞IO线程, 故不推荐直接调用WebSocketSessionManager中的方法
     * @param manager ApplicationContext 中的 WebSocketSessionManager Bean
     */
    @Deprecated
    public static void setSessionManager(WebSocketSessionManager manager) {
        // 避免重复赋值
        if (ChatRoomEndpoint.sessionManager == null) {
            ChatRoomEndpoint.sessionManager = manager;
        }
    }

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
        // 步骤 1: 从连接的查询参数中获取 ticket
        String ticket = getQueryParam(session, "ticket");
        if (!StringUtils.hasText(ticket)) {
            log.warn("[WebSocket] Connection attempt without ticket. SessionId: {}. Closing session.", session.getId());
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Ticket is required."));
            return;
        }

        log.debug("[WebSocket] onOpen - Received ticket: {}", ticket);

        // 步骤 2: 使用 ticket 从 Redis 中查找关联信息
        String ticketKey = RedisKeyEnum.WS_TICKET.format(ticket);
        Map<String, String> ticketData = redisCache.hGetAll(ticketKey);

        // 步骤 3: 验证 ticket 是否有效
        if (ticketData.isEmpty()) {
            log.warn("[WebSocket] Invalid or expired ticket received: {}. Closing session.", ticket);
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid or expired ticket."));
            return;
        }

        // 步骤 4: 关键！验证成功后，立即从 Redis 中删除 ticket，确保其一次性
        if (!redisCache.delete(ticketKey)) {
            log.error("[WebSocket] CRITICAL: Failed to delete ticket: {}. Potential replay attack. Closing session.", ticket);
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Ticket cleanup failed."));
            return;
        }

        // 步骤 5: 从 ticket 数据中解析出 userId 和 roomId
        String userId = ticketData.get("userId");
        String roomId = ticketData.get("roomId");

        log.info("[WebSocket] Connection opened and authenticated successfully. SessionId: {}, UserId: {}, RoomId: {}", session.getId(), userId, roomId);

        eventPublisher.publishEvent(new WebSocketConnectedEvent(session, userId, roomId));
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
        // 从 session 属性中安全地获取已认证的用户和房间信息
        String userId = session.getUserProperties().get("userId").toString();
        String roomId = session.getUserProperties().get("roomId").toString();
        // 更新 Session 的最后活跃时间
        session.getUserProperties().put("lastActiveTime", System.currentTimeMillis());

        // 安全检查：如果 session 中没有用户信息，说明该连接未通过 onOpen 的认证，应拒绝处理
        if (userId == null || roomId == null) {
            log.warn("[WebSocket] Received message from an unauthenticated session: {}. Closing.", session.getId());
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Session not authenticated."));
            } catch (IOException e) { /* 忽略关闭时的异常 */ }
            return;
        }

        log.debug("[WebSocket] Message received. RoomId: {}, UserId: {}, Message: {}", roomId, userId, message);

        // 关键：处理心跳请求 (ping/pong)
        if ("ping".equalsIgnoreCase(message)) {
            try {
                session.getBasicRemote().sendText("pong");
                log.debug("[WebSocket] Responded pong to UserId: {}", userId);
            } catch (IOException e) {
                log.warn("[WebSocket] Failed to send pong to UserId: {}", userId, e);
            }
            return; // 心跳消息处理完毕，直接返回，不进入业务流程
        }

        try {
            // 【关键】将收到的消息解析为 Map
            Map<String, Object> messagePayload = JSON.parseObject(message, Map.class);
            String content = (String) messagePayload.get("content");
            // 【关键】尝试获取 receiverUserId
            Object receiverIdObj = messagePayload.get("receiverUserId");
            String receiverUserId = "0"; // 默认为公屏
            if (receiverIdObj != null) {
                receiverUserId = String.valueOf(String.valueOf(receiverIdObj));
            }

            // 将收到的业务消息封装成标准化的 DTO
            ChatMessageDTO dto = ChatMessageDTO.builder()
                    .roomId(roomId)
                    .senderUserId(userId)
                    .content(content)
                    .receiverUserId(receiverUserId) // 设置接收者
                    .messageType(0)
                    .sentAt(new Date())
                    .build();

            // 发布事件，将消息的处理权交给业务层
            log.debug("[WebSocket] Publishing ChatMessageReceivedEvent for RoomId: {}", roomId);
            eventPublisher.publishEvent(new ChatMessageReceivedEvent(dto));
        } catch (Exception e) {
            log.warn("[WebSocket] Failed to parse message from UserId: {}. Message: {}", userId, message, e);
            // 可以选择关闭连接或忽略该消息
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
        String userId = String.valueOf(session.getUserProperties().get("userId"));
        String roomId = String.valueOf(session.getUserProperties().get("roomId"));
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
