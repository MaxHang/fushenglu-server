package com.fushenglu.game.room.service.listener;

import com.fushenglu.game.room.api.RoomService;
import com.fushenglu.game.system.common.core.event.UserLeftRoomEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @author MaxHang
 */
@Component("gameEventListener")
@RequiredArgsConstructor
public class GameEventListener {
    private final RoomService roomService;

    // 监听 WebSocket 层发来的断线事件
    @Async
    @EventListener
    public void handleUserLeft(UserLeftRoomEvent event) {
        // 调用统一的业务方法
        roomService.leaveRoom(Long.valueOf(event.getRoomId()), Long.valueOf(event.getUserId()));
    }
}
