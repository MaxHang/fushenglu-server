package com.fushenglu.game.room.service.listener;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.MessageQueueService;
import com.fushenglu.game.room.manager.persistence.ChatMessagePersistence;
import com.fushenglu.game.system.common.core.constant.Constants;
import com.fushenglu.game.system.common.core.constant.RoomRedisConstants;
import com.fushenglu.game.system.common.core.constant.WsConstants;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.ChatMessageReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 聊天消息事件监听器
 *
 * <p>
 *     <b>
 *     todo: 将消息事件发布修改为所有服务器实例都能共享的"广播频道", 例如 Redis Pub/Sub 或 Kafka。
 *     </b>
 *     这样可以确保无论用户连接到哪个服务器实例，都能接收到消息。
 * </p>
 *
 * <p>
 * 职责 (事件消费者 & 生产者):
 * 1. 监听由 WebSocket 端点发布的 {@link ChatMessageReceivedEvent}。
 * 2. 调用服务对消息进行业务处理（例如，持久化、敏感词过滤）。
 * 3. 处理完毕后，决定是否以及如何将消息广播出去，通过发布(应用内部事件 或者 广播频道)来实现。
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatMessageListener {
    private final MessageQueueService messageQueueService;
    private final RedisCache redisCache;

    /**
     * 处理从 WebSocket 层接收到的聊天消息。
     * 客户端发送的消息已经是完整的 ChatMsg JSON，服务器只需要转发。
     *
     * @param event 消息接收事件实例
     */
    @Async // 关键：将整个业务处理流程异步化，快速释放 WebSocket 的IO线程
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        log.debug("[GameService] Handling ChatMessageReceivedEvent. RoomId: {}, Sender: {}, isPrivate: {}",
                event.getRoomId(), event.getSenderUserId(), event.isPrivate());

        String roomId = event.getRoomId();
        String senderUserId = event.getSenderUserId();
        String messageJson = event.getMessageJson(); // ChatMsg 序列化的 JSON 字符串
        boolean isPrivate = event.isPrivate();
        String receiverUserId = event.getReceiverUserId();

        // 步骤 1: 【实时响应】直接转发消息到 Redis Pub/Sub
        if (isPrivate) {
            // 私聊消息：发布到私聊频道
            String channel = RedisKeyEnum.PUBSUB_DIRECT_MESSAGE_CHANNEL.getKeyTemplate();
            // 私聊消息需要发送给发送者和接收者两个人
            List<String> targetUserIds = List.of(senderUserId, receiverUserId);
            Map<String, Object> payload = Map.of(
                    RoomRedisConstants.FIELD_USER_LIST, targetUserIds,
                    RoomRedisConstants.FIELD_MESSAGE, messageJson // 直接使用客户端发来的 ChatMsg JSON
            );

            log.debug("[GameService] Publishing PRIVATE message to Redis Channel: {}, targets: {}", channel, targetUserIds);
            redisCache.publish(channel, JSON.toJSONString(payload));
        } else {
            // 公屏消息：发布到广播频道
            String channel = RedisKeyEnum.PUBSUB_BROADCAST_CHANNEL.getKeyTemplate();
            Map<String, Object> payload = Map.of(
                    RoomRedisConstants.FIELD_ROOM_ID, roomId,
                    RoomRedisConstants.FIELD_MESSAGE, messageJson // 直接使用客户端发来的 ChatMsg JSON
            );

            log.debug("[GameService] Publishing BROADCAST message to Redis Channel: {}", channel);
            redisCache.publish(channel, JSON.toJSONString(payload));
        }

        // 步骤 2: 【异步持久化】（可选）保存聊天记录到数据库
        ChatMessageDTO messageDTO = ChatMessageDTO.builder()
                .roomId(roomId)
                .senderUserId(senderUserId)
                .receiverUserId(receiverUserId)
                .content(messageJson) // 存储原始消息 JSON
                .sentAt(new Date())
                .build();
        messageQueueService.submitMessageForPersistence(messageDTO);
    }
}
