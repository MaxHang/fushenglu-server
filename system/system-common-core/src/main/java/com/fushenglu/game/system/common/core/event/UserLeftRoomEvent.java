package com.fushenglu.game.system.common.core.event;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户已断开连接事件 (事实通知：WebSocket -> Service)
 *
 * <p><b>文件注释更新:</b></p>
 * <p>
 * 这是一个普通的 POJO 事件。当 WebSocket 端点的 @OnClose 被触发时发布。
 * 它只包含可以安全地进行异步和跨进程传递的标识符（ID），
 * 绝不包含 Session 对象本身。
 * </p>
 * @author MaxHang
 */
@Data
@AllArgsConstructor
public class UserLeftRoomEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 5846958430174130647L;

    /** 连接关联的房间 ID */
    private final String roomId;
    /** 连接关联的用户 ID */
    private final String userId;

    private final String reason;
}
