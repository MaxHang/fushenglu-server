package com.fushenglu.game.room.manager.persistence;

import com.fushenglu.game.room.manager.entity.ChatMessages;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;

/**
* @author xyh
* @description 针对表【chat_messages(聊天信息归档表)】的数据库操作Service
* @createDate 2025-09-29 19:44:54
*/
public interface ChatMessagePersistence extends IService<ChatMessages> {

    void saveChatMessage(ChatMessageDTO chatMessageDTO);
}
