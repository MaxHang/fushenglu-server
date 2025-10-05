package com.fushenglu.game.room.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.room.manager.entity.ChatMessages;
import com.fushenglu.game.room.manager.persistence.ChatMessagePersistence;
import com.fushenglu.game.room.manager.mapper.ChatMessagesMapper;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import org.springframework.stereotype.Repository;

/**
* @author xyh
* @description 针对表【chat_messages(聊天信息归档表)】的数据库操作Service实现
* @createDate 2025-09-29 19:44:54
*/
@Repository
public class ChatMessagePersistenceImpl extends ServiceImpl<ChatMessagesMapper, ChatMessages>
    implements ChatMessagePersistence {

    @Override
    public void saveChatMessage(ChatMessageDTO chatMessageDTO) {

    }
}




