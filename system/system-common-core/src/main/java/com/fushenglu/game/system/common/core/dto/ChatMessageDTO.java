package com.fushenglu.game.system.common.core.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 聊天消息数据传输对象 (DTO)
 *
 * <p>
 * 作为一个纯粹的数据载体，用于在事件、服务层和组件之间传递标准化的消息数据。
 * 它的字段应该足够通用，以覆盖各种消息类型。
 * </p>
 * @author MaxHang
 */
@Data
@Builder
public class ChatMessageDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 8613106461854494351L;

    /** 房间ID */
    private String roomId;
    /** 发送者用户ID */
    private String senderUserId;
    /** 接收者用户ID (0) */
    private String receiverUserId;
    /** 消息内容 (通常是JSON字符串，以便承载复杂结构) */
    private String content;
    /** 消息发送时间 */
    private Date sentAt;
}