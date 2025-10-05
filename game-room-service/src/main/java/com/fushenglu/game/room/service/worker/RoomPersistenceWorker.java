package com.fushenglu.game.room.service.worker;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.room.manager.entity.GameRooms;
import com.fushenglu.game.room.manager.persistence.GameRoomPersitence;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

/**
 * 房间信息持久化 Worker
 * <p>职责：从 Redis 队列中消费待持久化的房间信息，并将其写入 MySQL 数据库。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoomPersistenceWorker {

    private final RedisCache redisCache;
    private final GameRoomPersitence gameRoomPersitence;

    @Scheduled(fixedDelayString = "${game.room.persistence.delay:1000}", initialDelay = 5000)
    public void processRoomQueue() {
        // 使用 LPOP 逐个处理，因为创建房间的频率通常远低于聊天消息
        String roomKey = RedisKeyEnum.GAME_ROOM_PERSISTENCE_QUEUE.format();
        Optional<String> jsonRoomOpt = redisCache.lPop(roomKey, String.class);

        if (jsonRoomOpt.isPresent()) {
            String jsonRoom = jsonRoomOpt.get();
            try {
                RoomInfoVO roomDTO = JSON.parseObject(jsonRoom, RoomInfoVO.class);
                log.info("[RoomWorker] Persisting room from queue. RoomId: {}", roomDTO.getRoomId());

                // 检查数据库中是否已存在（例如，防止因 worker 重启导致的重复消费）
                if (gameRoomPersitence.getById(roomDTO.getRoomId()) == null) {
                    GameRooms gameRoom = convertDtoToEntity(roomDTO);
                    gameRoomPersitence.save(gameRoom);
                    log.info("[RoomWorker] Room {} persisted successfully.", roomDTO.getRoomId());
                } else {
                    log.warn("[RoomWorker] Room {} already exists in database. Skipping persistence.", roomDTO.getRoomId());
                }
            } catch (Exception e) {
                log.error("[RoomWorker] Failed to process room from queue. Data: {}", jsonRoom, e);
                // 生产环境应将错误消息推入“死信队列”以便人工干预
                // redisCache.rPush("mq:room:persistence_dead_letter_queue", jsonRoom);
            }
        }
    }

    private GameRooms convertDtoToEntity(RoomInfoVO dto) {
        GameRooms entity = new GameRooms();
        entity.setId(Long.valueOf(dto.getRoomId()));
        entity.setRoomCode(dto.getRoomCode());
        entity.setRoomName(dto.getRoomName());
        entity.setCreatorId(dto.getCreatorId());
        entity.setScriptId(1L); // 示例，应从DTO获取
        entity.setStatus(0); // WAITING
        entity.setCreatedAt(new Date());
        entity.setUpdatedAt(new Date());
        return entity;
    }
}