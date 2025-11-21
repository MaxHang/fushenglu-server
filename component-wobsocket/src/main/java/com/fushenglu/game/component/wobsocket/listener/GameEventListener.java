package com.fushenglu.game.component.wobsocket.listener;

import com.alibaba.fastjson2.JSON;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.system.common.core.constant.Constants;
import com.fushenglu.game.system.common.core.dto.ChatMsg;
import com.fushenglu.game.system.common.core.enums.ChatMessageType;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.BroadcastToRoomEvent;
import com.fushenglu.game.system.common.core.event.UserLeftRoomEvent;
import com.fushenglu.game.system.common.core.event.UserJoinedRoomEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @author MaxHang
 */
@Slf4j
@Component("webSocketGameEventListener")
@RequiredArgsConstructor
public class GameEventListener {
    private final ApplicationEventPublisher eventPublisher;
    private final RedisCache redisCache;

    @Async
    @EventListener
    public void onUserJoined(UserJoinedRoomEvent event) {
        // 当用户加入房间后，触发人数更新广播
        broadcastPlayerCount(event.getRoomId());
    }

    @Async
    @EventListener
    public void onUserLeft(UserLeftRoomEvent event) {
        // 当用户离开房间后，也触发人数更新广播
        broadcastPlayerCount(event.getRoomId());
    }

    /**
     * 广播指定房间的当前玩家数量
     */
    private void broadcastPlayerCount(String roomId) {
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        long playerCount = redisCache.sCard(roomPlayersKey);

        log.debug("[WebSocketService] Broadcasting player count update for room {}: {}", roomId, playerCount);

        // 构建一个标准的消息格式
        ChatMsg chatMsg = ChatMsg.builder()
                .type(ChatMessageType.CHAT.getCode())
                .from(Constants.DEFAULT_SYSTEM_NAME)
                .to(null)
                .content("Player count updated: " + playerCount)
                .isPrivate(false)
                .objType(null)
                .objId(null)
                .objCount(null)
                .objOps(null)
                .build();
        String message = JSON.toJSONString(chatMsg);
        log.debug("[WebSocketService] Broadcasting player count update for room {}: {}", roomId, message);

        // 发布广播事件
        eventPublisher.publishEvent(new BroadcastToRoomEvent(roomId, message));
    }
}
