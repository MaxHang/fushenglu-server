package com.fushenglu.game.room.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 聊天信息归档表
 * @TableName chat_messages
 */
@TableName(value ="chat_messages")
@Data
public class ChatMessages {
    /**
     * 消息ID (应用生成)
     */
    @TableId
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
     * 序列化的消息内容
     */
    private String content;

    /**
     * 发送时间(毫秒精度, 应用设置)
     */
    private Date sentAt;
}