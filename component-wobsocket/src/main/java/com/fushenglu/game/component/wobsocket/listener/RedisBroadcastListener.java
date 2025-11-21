package com.fushenglu.game.component.wobsocket.listener;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.constant.RoomRedisConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Redis 广播消息订阅者
 *
 * 职责：监听 Redis Pub/Sub 频道，接收来自任何服务器实例的广播指令，
 * 并调用本地的 SessionManager 将消息推送给连接在本机上的用户。
 *
 * 约定消息体格式：
 * {
 *   "roomId": "123456",
 *   "message": "ChatMsg JSON字符串"
 * }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisBroadcastListener implements MessageListener {
    private final WebSocketSessionManager sessionManager;


    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String payload = new String(message.getBody());
            log.debug("[RedisListener] Received broadcast message: {}", payload);

            // 解析消息体，获取 roomId 和 真正要发送的消息
            Map<String, Object> data = JSON.parseObject(payload, Map.class);
            String roomId = String.valueOf(String.valueOf(data.get(RoomRedisConstants.FIELD_ROOM_ID)));
            String messageToSend = (String) data.get(RoomRedisConstants.FIELD_MESSAGE);

            // 【关键】调用本地的 SessionManager 执行广播
            // SessionManager 的内部逻辑会确保只发送给连接在本机上的用户
            sessionManager.broadcastToRoom(roomId, messageToSend);

        } catch (Exception e) {
            log.error("[RedisListener] Error handling broadcast message.", e);
        }
    }
}
