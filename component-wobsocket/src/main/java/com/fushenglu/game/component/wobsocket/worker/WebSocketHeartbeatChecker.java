package com.fushenglu.game.component.wobsocket.worker;

import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.constant.WsConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * WebSocket 心跳检测与僵尸连接清理器
 *
 * <p>
 * 职责:
 * <li>1. 定期扫描所有在本机上的 WebSocket 连接。</li>
 * <li>2. 检查每个连接的最后活跃时间。</li>
 * <li>3. 如果一个连接长时间（超过心跳超时阈值）没有收到任何消息，
 *    则判定其为“僵尸连接”，并由服务器主动关闭它。</li>
 * </p>
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHeartbeatChecker {
    private final WebSocketSessionManager sessionManager;

    // 心跳超时时间，例如 60 秒。如果 60 秒内未收到任何消息，则断开连接。
    private static final long HEARTBEAT_TIMEOUT_MS = 60 * 1000;

    /**
     * 定时任务，每隔一段时间（如 30 秒）执行一次连接检查。
     * 这个执行间隔应该短于超时时间。
     */
    @Scheduled(fixedDelayString = "${websocket.heartbeat.check-interval:30000}")
    public void checkConnections() {
        long now = System.currentTimeMillis();
        log.debug("[Heartbeat] Running zombie connection check...");

        // 遍历所有本地 Session
        sessionManager.getLocalSessions().forEach((sessionId, session) -> {
            if (!session.isOpen()) {
                return; // 如果会话已经关闭，跳过
            }

            // 获取最后活跃时间
            Object lastActiveTimeObj = session.getUserProperties().get(WsConstants.ATTR_LAST_ACTIVE_TIME);
            long lastActiveTime = (lastActiveTimeObj != null) ? (long) lastActiveTimeObj : 0L;

            // 检查是否超时
            if (now - lastActiveTime > HEARTBEAT_TIMEOUT_MS) {
                String userId = String.valueOf(session.getUserProperties().get(WsConstants.ATTR_USER_ID));
                log.warn("[Heartbeat] Zombie connection detected for SessionId: {}, UserId: {}. Closing connection due to inactivity.", sessionId, userId);

                try {
                    // 主动关闭连接，这将自动触发 @OnClose 中的所有清理逻辑
                    session.close();
                } catch (IOException e) {
                    log.error("[Heartbeat] Error while closing zombie connection for SessionId: {}", sessionId, e);
                }
            }
        });
        log.debug("[Heartbeat] Zombie connection check finished.");
    }
}
