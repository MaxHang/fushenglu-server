package com.fushenglu.game.room.manager.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 房间玩家历史记录表
 * @TableName game_room_players
 */
@TableName(value ="game_room_players")
@Data
public class GameRoomPlayers {
    /**
     * 记录ID (应用生成)
     */
    @TableId
    private Long id;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户本次使用的角色实例ID
     */
    private Long userCharacterId;

    /**
     * 加入时间 (应用设置)
     */
    private Date joinedAt;
}