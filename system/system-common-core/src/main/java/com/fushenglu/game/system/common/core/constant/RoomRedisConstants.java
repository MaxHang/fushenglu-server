package com.fushenglu.game.system.common.core.constant;

/**
 * 房间在 Redis 中的数据结构字段常量。
 * <p>
 * 主要描述 GAME_ROOM_INFO Hash 中的字段名，以及与房间相关的计数字段，
 * 方便 RoomService、WebSocket 等多个模块共享同一套约定，避免魔法字符串。
 * </p>
 */
public interface RoomRedisConstants {

    // ======================= GAME_ROOM_INFO Hash 字段 =======================

    /** 房间ID */
    String FIELD_ID = "id";
    /** 剧本/模组ID */
    String FIELD_MOD_ID = "modId";
    /** 房间邀请码/短码 */
    String FIELD_ROOM_CODE = "roomCode";
    /** 房间名称 */
    String FIELD_ROOM_NAME = "roomName";
    /** 房主用户ID */
    String FIELD_OWNER_USER_ID = "ownerUserId";
    /** 房间当前状态（枚举RoomStatus的code字符串形式） */
    String FIELD_STATUS = "status";
    /** 房间ID */
    String FIELD_ROOM_ID = "roomId";
    /** 房间用户ID字符串列表 */
    String FIELD_USER_LIST = "userIds";
    /** 房间公告/消息 */
    String FIELD_MESSAGE = "message";

    /** 预留：房间密码 */
    String FIELD_PASSWORD = "password";

    // ======================= 计数字段 =======================

    /** 当前玩家数量 */
    String FIELD_PLAYER_COUNT = "playerCount";
}

