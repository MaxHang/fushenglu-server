package com.fushenglu.game.room.manager.entity;

import java.util.Date;
import lombok.Data;

/**
 * 房间玩家历史记录表
 * @TableName game_room_players
 */
@Data
public class GameRoomPlayers {
    /**
     * 记录ID (应用生成)
     */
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
        GameRoomPlayers other = (GameRoomPlayers) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getRoomId() == null ? other.getRoomId() == null : this.getRoomId().equals(other.getRoomId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getUserCharacterId() == null ? other.getUserCharacterId() == null : this.getUserCharacterId().equals(other.getUserCharacterId()))
            && (this.getJoinedAt() == null ? other.getJoinedAt() == null : this.getJoinedAt().equals(other.getJoinedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getRoomId() == null) ? 0 : getRoomId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getUserCharacterId() == null) ? 0 : getUserCharacterId().hashCode());
        result = prime * result + ((getJoinedAt() == null) ? 0 : getJoinedAt().hashCode());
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
        sb.append(", userId=").append(userId);
        sb.append(", userCharacterId=").append(userCharacterId);
        sb.append(", joinedAt=").append(joinedAt);
        sb.append("]");
        return sb.toString();
    }
}