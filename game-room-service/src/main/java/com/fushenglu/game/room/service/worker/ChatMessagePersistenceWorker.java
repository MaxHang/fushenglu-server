package com.fushenglu.game.room.service.worker;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.fushenglu.game.common.core.util.SnowflakeIdGenerator;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.manager.entity.ChatMessages;
import com.fushenglu.game.room.manager.persistence.ChatMessagePersistence;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatMessagePersistenceWorker {

    private final RedisCache redisCache;
    private final ChatMessagePersistence chatMessagePersistence;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    @Scheduled(fixedDelayString = "${game.chat.persistence.delay:500}", initialDelay = 3000)
    public void processChatQueue() {
        String queueKey = RedisKeyEnum.CHAT_MESSAGE_PERSISTENCE_QUEUE.format();
        log.debug("[ChatWorker] Processing ChatMessagePersistenceWorker. QueueKey: {}", queueKey);
        Optional<String> messageOpt = redisCache.lPop(queueKey, String.class);

        if (messageOpt.isEmpty()) {
            log.debug("[ChatWorker] No message found in redis, create a new one");
            return;
        }

        String jsonMessage = messageOpt.get();
        try {
            ChatMessageDTO messageDTO = JSON.parseObject(jsonMessage, ChatMessageDTO.class);
            ChatMessages entity = convertDtoToEntity(messageDTO);
            chatMessagePersistence.save(entity);
            log.info("[ChatWorker] Message persisted. roomId={}, sender={}",
                    entity.getRoomId(), entity.getSenderUserId());
        } catch (Exception e) {
            log.error("[ChatWorker] Failed to persist chat message. payload={}", jsonMessage, e);
            // TODO: push to dead-letter queue if needed
        }
    }

    private ChatMessages convertDtoToEntity(ChatMessageDTO dto) {
        ChatMessages entity = new ChatMessages();
        entity.setId(snowflakeIdGenerator.nextId());
        entity.setRoomId(Long.valueOf(dto.getRoomId()));
        entity.setSenderUserId(Long.valueOf(dto.getSenderUserId()));
        entity.setReceiverUserId(Long.valueOf(dto.getReceiverUserId()));
        entity.setContent(dto.getContent());
        entity.setSentAt(dto.getSentAt() == null ? new Date() : dto.getSentAt());
        return entity;
    }
}
