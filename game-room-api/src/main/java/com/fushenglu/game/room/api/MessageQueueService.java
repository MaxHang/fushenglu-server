package com.fushenglu.game.room.api;

import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;

/**
 * @author MaxHang
 */
public interface MessageQueueService {

    void submitMessageForPersistence(ChatMessageDTO messageDTO);

    /**
     * 将创建的房间信息提交给持久化队列
     * @param roomInfoDTO 房间信息
     */
    void submitRoomForPersistence(RoomInfoVO roomInfoDTO);
}
