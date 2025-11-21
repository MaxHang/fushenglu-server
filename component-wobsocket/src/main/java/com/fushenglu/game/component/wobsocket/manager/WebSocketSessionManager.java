package com.fushenglu.game.component.wobsocket.manager;

import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import jakarta.websocket.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket Session 分布式管理器 (基于 Redis)
 *
 * <p>
 * 该管理器的核心设计是将连接本身（Session）与连接的元数据（属于哪个用户/房间）分离。
 * <ul>
 *   <li><b>本地内存 (LOCAL_SESSIONS)</b>: 存储本服务器实例上的所有 WebSocket Session 对象。这是执行物理发送操作的基础。</li>
 *   <li><b>Redis</b>: 存储所有连接的元数据和关系，作为所有服务器实例共享的“单一事实来源”。</li>
 * </ul>
 * </p>
 *
 * <p>
 * 主要职责:
 * 1. 管理本地 Session 的生命周期。
 * 2. 在 Redis 中维护 用户 -> Session -> 房间 的双向关系映射。
 * 3. 提供向单个用户或整个房间广播消息的能力。
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketSessionManager {

    private final RedisCache redisCache;

    /**
     * 仅存储本服务器实例上的所有活跃 WebSocket 连接。
     * Key: Session ID (String)
     * Value: WebSocket Session 对象
     *
     * 这是执行物理发送操作的唯一入口，必须是内存操作。
     */
    private static final Map<String, Session> LOCAL_SESSIONS = new ConcurrentHashMap<>();

    /**
     * 在 WebSocket 连接建立时调用。
     * 此方法由 ChatRoomEndpoint 在 ticket 验证成功后调用。
     *
     *
     * @param session 新建立的 WebSocket Session 对象，其用户属性中已包含 userId 和 roomId。
     */
    public void onOpen(Session session) {
        String sessionId = session.getId();
        String userId = String.valueOf(session.getUserProperties().get("userId"));

        if (userId == null) {
            log.error("[WebSocketManager] CRITICAL: onOpen called with a session that has no userId property. SessionId: {}", sessionId);
            return;
        }

        log.debug("[WebSocketManager] onOpen - Registering SessionId: {}, UserId: {}", sessionId, userId);

        // 步骤 1: 将新的 Session 对象存入本地内存
        LOCAL_SESSIONS.put(sessionId, session);

        // 步骤 2: 在 Redis 中建立 User -> SessionId 的映射，并清理旧的连接（如果有）
        // 这处理了用户在旧连接未正常关闭的情况下，又建立了新连接的场景（例如浏览器刷新）
        String userSessionKey = RedisKeyEnum.WS_USER_SESSION_ID.format(userId);
        redisCache.get(userSessionKey).ifPresent(oldSessionId -> {
            log.warn("[WebSocketManager] User {} has an existing session {}. It will be replaced by new session {}. This might indicate an improper disconnect.", userId, oldSessionId, sessionId);
            // （可选）可以尝试主动关闭旧的session，如果它还存在于本服务器的话
            Session oldSession = LOCAL_SESSIONS.get(oldSessionId);
            if (oldSession != null && oldSession.isOpen()) {
                try {
                    oldSession.close();
                } catch (IOException e) {
                    log.warn("[WebSocketManager] Failed to close old session {} for user {}", oldSessionId, userId, e);
                }
            }
        });
        redisCache.set(userSessionKey, sessionId);

        // 步骤 3: 在 Redis 中存储 Session 的基本信息 (SessionId -> UserId)
        String sessionInfoKey = RedisKeyEnum.WS_SESSION_INFO.format(sessionId);
        redisCache.hSet(sessionInfoKey, "userId", userId);
    }

    /**
     * 在 WebSocket 连接关闭后被异步调用。
     * 这是清理逻辑的核心，需要保证健壮性。
     * <b>此方法必须是幂等的，并且只依赖 sessionId。</b>
     *
     * @param sessionId 已关闭的 WebSocket Session 的 ID
     */
    public void onClose(String sessionId) {
        if (sessionId == null) {
            log.warn("[WebSocketManager] onClose called with null sessionId.");
            return;
        }

        log.debug("[WebSocketManager] onClose - Cleaning up for SessionId: {}", sessionId);

        // 步骤 1: 从本地内存中移除 Session 对象
        LOCAL_SESSIONS.remove(sessionId);

        // 步骤 2: 从 Redis 中获取此 Session 的关联信息（UserId 和 RoomId）
        String sessionInfoKey = RedisKeyEnum.WS_SESSION_INFO.format(sessionId);
        Map<String, String> sessionInfo = redisCache.hGetAll(sessionInfoKey);

        if (sessionInfo.isEmpty()) {
            log.warn("[WebSocketManager] onClose - No session info found in Redis for SessionId: {}. Cleanup might be incomplete.", sessionId);
            return;
        }

        // 步骤 3: 如果有关联的 UserId，则进行清理
        String userId = sessionInfo.get("userId");
        if (userId != null) {
            log.debug("[WebSocketManager] onClose - Found associated UserId: {}", userId);

            // 清理 User -> SessionId 的映射。
            // 关键：为了防止误删新连接的映射，只在 Redis 中存储的 sessionId 与当前关闭的 sessionId 一致时才删除。
            String userSessionKey = RedisKeyEnum.WS_USER_SESSION_ID.format(userId);
            redisCache.get(userSessionKey).ifPresent(currentSessionId -> {
                if(sessionId.equals(currentSessionId)) {
                    redisCache.delete(userSessionKey);
                    log.debug("[WebSocketManager] onClose - Deleted User->Session mapping for UserId: {}", userId);
                } else {
                    log.warn("[WebSocketManager] onClose - User {} already has a new session {}. Skipping deletion of User->Session mapping.", userId, currentSessionId);
                }
            });

            // 步骤 4: 如果有关联的 RoomId，则将用户从房间中移除
            String roomId = sessionInfo.get("roomId");
            if (roomId != null) {
                leaveRoom(roomId, userId);
            }
        }

        // 步骤 5: 最后，删除 Session 自身的信息 Hash
        redisCache.delete(sessionInfoKey);
        log.debug("[WebSocketManager] onClose - Cleanup finished for SessionId: {}", sessionId);
    }

    /**
     * 将一个用户加入到指定的房间 (由 ChatRoomEndpoint 调用)。
     * 
     * <p><b>职责分离说明：</b></p>
     * <ul>
     *   <li>GAME_ROOM_PLAYERS - 由 RoomService 管理，表示房间成员关系（业务层）</li>
     *   <li>GAME_ROOM_ONLINE_PLAYERS - 由本类管理，表示当前在线用户（连接层）</li>
     * </ul>
     * <p>WebSocket 断开时只清理在线状态，不影响业务层的成员关系，从而支持断线重连。</p>
     *
     * @param roomId 要加入的房间 ID
     * @param userId 要加入的用户 ID
     */
    public void joinRoom(String roomId, String userId) {
        log.debug("[WebSocketManager] joinRoom - UserId: {} joining RoomId: {}", userId, roomId);

        // ✅ 只操作在线玩家集合（连接层的职责）
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        redisCache.sAdd(roomOnlinePlayersKey, String.valueOf(userId));

        // 步骤 2: 更新该用户 Session 的信息，添加 roomId 字段
        String userSessionKey = RedisKeyEnum.WS_USER_SESSION_ID.format(userId);
        redisCache.get(userSessionKey).ifPresent(sessionId -> {
            log.debug("[WebSocketManager] joinRoom - Associating RoomId: {} with SessionId: {}", roomId, sessionId);
            String sessionInfoKey = RedisKeyEnum.WS_SESSION_INFO.format(sessionId);
            redisCache.hSet(sessionInfoKey, "roomId", roomId);
        });
        
        log.info("[WebSocketManager] User {} is now ONLINE in room {}", userId, roomId);
    }

    /**
     * 将一个用户从指定的房间移除（仅移除在线状态）。
     * 
     * <p><b>注意：</b>此方法只清理在线状态，不清理业务层的成员关系。
     * 这样设计是为了支持断线重连 - 用户断网后仍保留在房间成员列表中。</p>
     *
     * @param roomId 房间 ID
     * @param userId 用户 ID
     */
    public void leaveRoom(String roomId, String userId) {
        log.debug("[WebSocketManager] leaveRoom - UserId: {} going offline in RoomId: {}", userId, roomId);
        
        // ✅ 只操作在线玩家集合（连接层的职责）
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        redisCache.sRem(roomOnlinePlayersKey, String.valueOf(userId));
        
        log.info("[WebSocketManager] User {} is now OFFLINE in room {} (can reconnect)", userId, roomId);
    }

    /**
     * 向指定房间的所有在线成员广播消息。
     * 
     * <p><b>注意：</b>只向在线用户发送消息，离线用户不会收到。</p>
     *
     * @param roomId  目标房间 ID
     * @param message 要发送的消息文本 (通常是 JSON 字符串)
     */
    public void broadcastToRoom(String roomId, String message) {
        // ✅ 使用在线玩家集合
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        Set<String> onlineUserIds = redisCache.sMembers(roomOnlinePlayersKey, String.class);

        if (onlineUserIds.isEmpty()) {
            log.debug("[WebSocketManager] broadcastToRoom - No online users in RoomId: {}. Skipping broadcast.", roomId);
            return;
        }

        log.debug("[WebSocketManager] broadcastToRoom - Broadcasting to {} online users in RoomId: {}.", onlineUserIds.size(), roomId);
        for (String userId : onlineUserIds) {
            sendMessageToUser(userId, message);
        }
    }

    /**
     * 向单个指定用户发送消息。
     *
     * @param userId  目标用户 ID
     * @param message 要发送的消息文本
     */
    public void sendMessageToUser(String userId, String message) {
        // 步骤 1: 通过 UserId 从 Redis 查找对应的 SessionId
        String userSessionKey = RedisKeyEnum.WS_USER_SESSION_ID.format(userId);
        redisCache.get(userSessionKey).ifPresent(sessionId -> {
            // 步骤 2: 使用 SessionId 从本地内存中查找 Session 对象
            Session session = LOCAL_SESSIONS.get(sessionId);

            // 步骤 3: 关键检查！只对存在于本服务器实例上的、且处于打开状态的 Session 发送消息
            if (session != null && session.isOpen()) {
                log.info("[WebSocketManager] sendMessageToUser - Sending message to UserId: {} via SessionId: {} (local)", userId, sessionId);
                log.info("[WebSocketManager] sendMessage: {}", message);
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("[WebSocketManager] sendMessageToUser - Failed to send message to SessionId: {}. Error: {}", sessionId, e.getMessage());
                }
            } else {
                log.debug("[WebSocketManager] sendMessageToUser - Session not found or closed locally for SessionId: {}. User might be on another server instance.", sessionId);
            }
        });
    }

    /**
     * (可选) 主动关闭一个用户的 WebSocket 连接。
     * 例如，在 Controller 调用“退出房间”后，可以调用此方法。
     *
     * @param userId 目标用户ID
     * @param reason 断开原因
     */
    public void closeSessionForUser(String userId, String reason) {
        // 1. 从 Redis 找到该用户的 sessionId
        String userSessionKey = RedisKeyEnum.WS_USER_SESSION_ID.format(userId);
        redisCache.get(userSessionKey).ifPresent(sessionId -> {
            // 2. 从本地内存中找到 Session 对象
            Session session = LOCAL_SESSIONS.get(sessionId);
            // 3. 如果 Session 存在于本服务器实例上且是打开的
            if (session != null && session.isOpen()) {
                try {
                    log.info("[WebSocketManager] Actively closing session {} for user {} with reason: {}", sessionId, userId, reason);
                    // 4. 调用 close()。这将自动触发 endpoint 的 @OnClose 方法，
                    // 从而执行所有标准的清理逻辑 (onClose -> sessionManager.onClose)。
                    session.close(); // 调用 close 会自动触发 onClose 清理逻辑
                } catch (IOException e) {
                    log.error("[WebSocketManager] Failed to actively close session {} for user {}", sessionId, userId, e);
                }
            } else {
                log.debug("[WebSocketManager] closeSessionForUser - Session for user {} is not on this server instance.", userId);
            }
        });
    }

    /**
     * <p>获取所有本地活跃的Session</p>
     * @return Session Map 的一个不可变视图
     */
    public Map<String, Session> getLocalSessions() {
        return Collections.unmodifiableMap(LOCAL_SESSIONS);
    }

    /**
     * 获取房间内当前在线的玩家列表
     * 
     * @param roomId 房间ID
     * @return 在线玩家的用户ID集合
     */
    public Set<String> getOnlinePlayers(String roomId) {
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        return redisCache.sMembers(roomOnlinePlayersKey, String.class);
    }

    /**
     * 获取房间内当前离线的玩家列表（在房间中但未连接）
     * 
     * @param roomId 房间ID
     * @return 离线玩家的用户ID集合
     */
    public Set<String> getOfflinePlayers(String roomId) {
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        
        Set<String> allPlayers = redisCache.sMembers(roomPlayersKey, String.class);
        Set<String> onlinePlayers = redisCache.sMembers(roomOnlinePlayersKey, String.class);
        
        allPlayers.removeAll(onlinePlayers);
        return allPlayers;
    }
    
    /**
     * 检查用户是否在房间中在线
     * 
     * @param roomId 房间ID
     * @param userId 用户ID
     * @return true 如果用户在线
     */
    public boolean isUserOnline(String roomId, String userId) {
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        return redisCache.sIsMember(roomOnlinePlayersKey, String.valueOf(userId));
    }

}
