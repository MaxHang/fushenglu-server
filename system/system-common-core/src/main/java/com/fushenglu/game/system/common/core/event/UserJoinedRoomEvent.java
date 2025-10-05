package com.fushenglu.game.system.common.core.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 用户已连接事件 (内部通知：WebSocket -> Service)
 *
 * <p>这是一个普通的 POJO 事件。
 * WebSocket发布，告知业务层一个连接已加入
 * </p>
 * @author MaxHang
 */
@Data
@AllArgsConstructor
public class UserJoinedRoomEvent {

    private String roomId;

    private String userId;
}
