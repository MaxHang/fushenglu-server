package com.fushenglu.game.system.common.core.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 断开指定用户连接事件 (出站：Service -> WebSocket)
 * <p>这是一个普通的 POJO 事件，代表一个命令。
 *     当业务逻辑需要强制关闭某个用户的 WebSocket 连接时发布此事件。
 * </p>
 * @author MaxHang
 */
@Getter
@AllArgsConstructor
public class DisconnectUserEvent {

    private final String userId;

    private final String reason;
}
