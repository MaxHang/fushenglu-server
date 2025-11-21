package com.fushenglu.game.component.wobsocket.listener;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.wobsocket.manager.WebSocketSessionManager;
import com.fushenglu.game.system.common.core.constant.RoomRedisConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Redis 私聊消息订阅者
 *
 * 约定消息体格式：
 * {
 *   "userIds": ["senderUserId", "receiverUserId"],
 *   "message": "ChatMsg JSON字符串"
 * }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDirectMessageListener implements MessageListener {
    private final WebSocketSessionManager sessionManager;


    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String payload = new String(message.getBody());
            log.debug("[RedisListener-Direct] Received direct message: {}", payload);

            Map<String, Object> data = JSON.parseObject(payload, Map.class);
            @SuppressWarnings("unchecked")
            List<String> userIds = (List<String>) data.get(RoomRedisConstants.FIELD_USER_LIST);
            String messageToSend = (String) data.get(RoomRedisConstants.FIELD_MESSAGE);

            // 遍历目标用户列表，逐个发送
            if (userIds != null) {
                for (String userId : userIds) {
                    sessionManager.sendMessageToUser(userId, messageToSend);
                }
            }
        } catch (Exception e) {
            log.error("[RedisListener-Direct] Error handling direct message.", e);
        }
    }
}
