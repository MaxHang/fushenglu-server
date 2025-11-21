package com.fushenglu.game.room.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.room.manager.entity.GameRooms;
import com.fushenglu.game.room.manager.persistence.GameRoomPersistence;
import com.fushenglu.game.room.manager.mapper.GameRoomsMapper;
import org.springframework.stereotype.Repository;

/**
* @author xyh
* @description 针对表【game_rooms(游戏房间表)】的数据库操作Service实现
* @createDate 2025-09-29 19:44:54
*/
@Repository
public class GameRoomPersistenceImpl extends ServiceImpl<GameRoomsMapper, GameRooms>
    implements GameRoomPersistence {

}




