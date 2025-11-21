package com.fushenglu.game.system.common.core.constant;

/**
 * @author MaxHang
 */
public interface Constants {

    public static final int ROOM_CODE_LENGTH = 6;

    public static final int USER_PASSWORD_MIN_LENGTH = 6;

    public static final int USER_PASSWORD_MAX_LENGTH = 16;

    /** 不存在的ID */
    public static final Long NULL_ID = 0L;

    /** 默认的房间状态 */
    public static final String DEFAULT_ROOM_STATUS = "-1";

    /** 默认系统名称 */
    public static final String DEFAULT_SYSTEM_NAME = "系统";

    // ======================= URL 查询参数 =======================

    /** 查询参数：ticket */
    String QUERY_PARAM_TICKET = "ticket";

    // ======================= Ticket Hash 字段 =======================

    /** Ticket Hash 字段：userId */
    String TICKET_FIELD_USER_ID = "userId";
    /** Ticket Hash 字段：roomId */
    String TICKET_FIELD_ROOM_ID = "roomId";
    /** Ticket Hash 字段：characterId */
    String TICKET_FIELD_CHARACTER_ID = "characterId";

    /** GM 角色名称 */
    String GM_CHARACTER_NAME = "GM";
}
