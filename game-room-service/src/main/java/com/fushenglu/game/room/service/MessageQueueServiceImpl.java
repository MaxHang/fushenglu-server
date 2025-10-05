package com.fushenglu.game.room.service;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.MessageQueueService;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author MaxHang
 */
@Service
@RequiredArgsConstructor
public class MessageQueueServiceImpl implements MessageQueueService {

    private final RedisCache redisCache;

    @Override
    public void submitMessageForPersistence(ChatMessageDTO messageDTO) {
        String roomKey = RedisKeyEnum.CHAT_MESSAGE_PERSISTENCE_QUEUE.format();
        redisCache.rPush(roomKey, JSON.toJSONString(messageDTO));
    }

    @Override
    @Async
    public void submitRoomForPersistence(RoomInfoVO roomInfoDTO) {
        String roomKey = RedisKeyEnum.GAME_ROOM_PERSISTENCE_QUEUE.format();
        redisCache.rPush(roomKey, JSON.toJSONString(roomInfoDTO));
    }
}
