package com.fushenglu.game.system.common.core.enums;

import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * Redis Key 统一管理枚举
 *
 * <p>
 * 职责:
 * 1. 集中定义所有 Redis Key 的模板和描述。
 * 2. 统一管理 Key 的过期时间。
 * 3. 提供格式化方法，避免在业务代码中硬编码和拼接 Key。
 * </p>
 * @author MaxHang
 */
@Getter
public enum RedisKeyEnum {
    // ======================== WebSocket & Session ========================
    WS_TICKET("ws:ticket:%s", "WebSocket 连接一次性票据", 30, TimeUnit.SECONDS),
    WS_USER_SESSION_ID("ws:user:%s:sid", "用户ID -> Session ID 的映射"),
    WS_SESSION_INFO("ws:session:%s", "Session ID -> {userId, roomId} 的信息 Hash"),

    // ======================== Game & Room ========================
    GAME_ROOM_INFO("game:room:info:%s", "房间核心信息 Hash"),
    GAME_ROOM_PLAYERS("game:room:%s:players", "房间内所有玩家的 userId Set（包括离线玩家）"),
    GAME_ROOM_ONLINE_PLAYERS("game:room:%s:online_players", "房间内当前在线玩家的 userId Set", 24, TimeUnit.HOURS),
    GAME_ROOM_CHARACTERS("game:room:%s:characters", "房间内玩家的角色名称映射 Hash (userId -> characterName)"),
    GAME_ROOM_CHARACTER_IDS("game:room:%s:character_ids", "房间内玩家的角色ID映射 Hash (userId -> characterId)"),
    GAME_ROOM_DISCONNECT_TIME("game:room:%s:disconnect:%s", "玩家断线时间戳 (roomId, userId)", 10, TimeUnit.MINUTES),
    GAME_ROOM_PERSISTENCE_QUEUE("game:room:persistence_queue", "房间信息持久化队列 (List)"),

    // ======================== Chat & Message ========================
    CHAT_USER_READ_PROGRESS("chat:user:%s:read:%s", "用户在房间的已读消息ID (userId, roomId)"),
    CHAT_MESSAGE_PERSISTENCE_QUEUE("mq:chat:persistence_queue", "聊天消息持久化队列 (List)"),

    // ======================== Pub/Sub Channels ========================
    PUBSUB_BROADCAST_CHANNEL("ws:broadcast", "用于跨服务器广播房间消息的频道"),
    PUBSUB_DIRECT_MESSAGE_CHANNEL("ws:direct", "用于跨服务器定向发送用户消息的频道");


    /** Key 的模板 */
    private final String keyTemplate;
    /** Key 的描述 */
    private final String description;
    /** 过期时间 (可选) */
    private final long timeout;
    /** 时间单位 (可选) */
    private final TimeUnit timeUnit;

    RedisKeyEnum(String keyTemplate, String description) {
        this(keyTemplate, description, -1, null);
    }

    RedisKeyEnum(String keyTemplate, String description, long timeout, TimeUnit timeUnit) {
        this.keyTemplate = keyTemplate;
        this.description = description;
        this.timeout = timeout;
        this.timeUnit = timeUnit;
    }

    /**
     * 格式化 Key
     * @param args 模板中的占位符参数
     * @return 格式化后的完整 Key
     */
    public String format(Object... args) {
        return String.format(this.keyTemplate, args);
    }
}
