package com.fushenglu.game.room.manager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 游戏房间表
 * @TableName game_rooms
 */
@TableName(value ="game_rooms")
@Data
public class GameRooms {
    /**
     * 房间ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 房间唯一代码 (应用生成)
     */
    private String roomCode;

    /**
     * 房间名称
     */
    private String roomName;

    /**
     * 模组ID
     */
    private Long modId;

    /**
     * 房主的用户ID
     */
    private Long creatorId;

    /**
     * 房间状态 (0:准备中, 1:游戏中, 2:已结束)
     */
    private Integer status;

    /**
     * 创建时间 (应用设置)
     */
    private Date createdAt;

    /**
     * 游戏开始时间 (应用设置)
     */
    private Date gameStartedAt;

    /**
     * 游戏结束时间 (应用设置)
     */
    private Date gameEndedAt;

    /**
     * 状态更新时间 (应用设置)
     */
    private Date updatedAt;
}