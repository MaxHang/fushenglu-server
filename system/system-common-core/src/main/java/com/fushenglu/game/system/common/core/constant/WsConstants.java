package com.fushenglu.game.system.common.core.constant;

/**
 * WebSocket 相关的协议与字段常量。
 * <p>
 * 专门负责维护 WebSocket 协议层面约定的字符串/数值，避免魔法值散落在各处。
 * 只包含与传输协议和约定字段名相关的常量，不涉及业务语义。
 * </p>
 */
public interface WsConstants {

    // ======================= 心跳协议 =======================

    /** WebSocket 心跳请求字符串 */
    String HEARTBEAT_PING = "ping";
    /** WebSocket 心跳响应字符串 */
    String HEARTBEAT_PONG = "pong";


    // ======================= Session 属性键 =======================

    /** Session 属性：userId */
    String ATTR_USER_ID = "userId";
    /** Session 属性：roomId */
    String ATTR_ROOM_ID = "roomId";
    /** Session 属性：characterId */
    String ATTR_CHARACTER_ID = "characterId";
    /** Session 属性：lastActiveTime */
    String ATTR_LAST_ACTIVE_TIME = "lastActiveTime";

    // ======================= 客户端消息字段 =======================

    /** 客户端消息字段：接收者用户ID（外层壳字段） */
    String FIELD_RECEIVER_USER_ID = "receiverUserId";
    /** 客户端消息字段：ChatMsg JSON 内容（外层壳字段） */
    String FIELD_CONTENT = "content";

    // ======================= 特殊标记值 =======================

    /** 公屏广播的特殊接收者ID，表示发送到房间所有人 */
    String BROADCAST_USER_ID = "0";
}

