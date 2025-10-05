package com.fushenglu.game.room.manager.entity;

import java.util.Date;
import lombok.Data;

/**
 * 聊天信息归档表
 * @TableName chat_messages
 */
@Data
public class ChatMessages {
    /**
     * 消息ID (应用生成)
     */
    private Long id;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 发送者用户ID
     */
    private Long senderUserId;

    /**
     * 接收者用户ID (0为公屏)
     */
    private Long receiverUserId;

    /**
     * 消息类型 (0:文本, 1:图片, 2:系统)
     */
    private Integer messageType;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 发送时间(毫秒精度, 应用设置)
     */
    private Date sentAt;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ChatMessages other = (ChatMessages) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
            && (this.getSenderUserId() == null ? other.getSenderUserId() == null : this.getSenderUserId().equals(other.getSenderUserId()))
            && (this.getReceiverUserId() == null ? other.getReceiverUserId() == null : this.getReceiverUserId().equals(other.getReceiverUserId()))
            && (this.getMessageType() == null ? other.getMessageType() == null : this.getMessageType().equals(other.getMessageType()))
            && (this.getContent() == null ? other.getContent() == null : this.getContent().equals(other.getContent()))
            && (this.getSentAt() == null ? other.getSentAt() == null : this.getSentAt().equals(other.getSentAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getSenderUserId() == null) ? 0 : getSenderUserId().hashCode());
        result = prime * result + ((getReceiverUserId() == null) ? 0 : getReceiverUserId().hashCode());
        result = prime * result + ((getMessageType() == null) ? 0 : getMessageType().hashCode());
        result = prime * result + ((getContent() == null) ? 0 : getContent().hashCode());
        result = prime * result + ((getSentAt() == null) ? 0 : getSentAt().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", roomId=").append(roomId);
        sb.append(", senderUserId=").append(senderUserId);
        sb.append(", receiverUserId=").append(receiverUserId);
        sb.append(", messageType=").append(messageType);
        sb.append(", content=").append(content);
        sb.append(", sentAt=").append(sentAt);
        sb.append("]");
        return sb.toString();
    }
}