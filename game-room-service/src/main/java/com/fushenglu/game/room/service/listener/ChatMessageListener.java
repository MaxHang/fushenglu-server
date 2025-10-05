package com.fushenglu.game.room.service.listener;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.MessageQueueService;
import com.fushenglu.game.room.manager.persistence.ChatMessagePersistence;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.ChatMessageReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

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
    private final ChatMessagePersistence persistenceService;
    private final MessageQueueService messageQueueService;
    private final ApplicationEventPublisher eventPublisher;
    private final RedisCache redisCache;

    /**
     * 处理从 WebSocket 层接收到的聊天消息。
     *
     * @param event 消息接收事件实例
     */
    @Async // 关键：将整个业务处理流程异步化，快速释放 WebSocket 的IO线程
    @EventListener
    public void handleChatMessageReceived(ChatMessageReceivedEvent event) {
        log.debug("[GameService] Handling ChatMessageReceivedEvent. RoomId: {}, Sender: {}",
                event.getChatMessageDTO().getRoomId(), event.getChatMessageDTO().getSenderUserId());

        ChatMessageDTO dto = event.getChatMessageDTO();

        // 步骤 1: 【实时响应】立即将消息封装并发布广播事件，确保最低延迟
        // 【关键改造】根据 receiverUserId 决定是广播还是私聊
        String messagePayload = JSON.toJSONString(dto);

        if (Objects.equals(dto.getReceiverUserId(), "0")) {
            // == 公屏消息，发布到广播频道 ==
            String channel = RedisKeyEnum.PUBSUB_BROADCAST_CHANNEL.getKeyTemplate();
            String payload = JSON.toJSONString(Map.of("roomId", dto.getRoomId(), "message", messagePayload));
            log.debug("[GameService] Publishing BROADCAST message to Redis Channel: {}", channel);
            redisCache.publish(channel, payload);
        } else {
            // == 私聊消息，发布到私聊频道 ==
            String channel = RedisKeyEnum.PUBSUB_DIRECT_MESSAGE_CHANNEL.getKeyTemplate();
            // 私聊消息也需要广播给发送者自己，以便在自己的聊天窗口中显示
            List<String> targetUserIds = List.of(dto.getSenderUserId(), dto.getReceiverUserId());
            String payload = JSON.toJSONString(Map.of("userIds", targetUserIds, "message", messagePayload));
            log.debug("[GameService] Publishing DIRECT message to Redis Channel: {}", channel);
            redisCache.publish(channel, payload);
        }

//        String broadcastMessage = JSON.toJSONString(dto);
//        log.debug("[GameService] Publishing BroadcastToRoomEvent for real-time delivery.");
//        eventPublisher.publishEvent(new BroadcastToRoomEvent(dto.getRoomId(), broadcastMessage));

        // (可选的业务逻辑，例如敏感词过滤，可以放在这里)

        // 步骤 2: 【后台任务】将消息推入持久化队列，等待后台 Worker 处理
        log.debug("[GameService] Submitting message to persistence queue.");
        messageQueueService.submitMessageForPersistence(dto);
    }
}
