package com.fushenglu.game.room.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.room.manager.entity.GameRoomPlayers;
import com.fushenglu.game.room.manager.persistence.GameRoomPlayersService;
import com.fushenglu.game.room.manager.mapper.GameRoomPlayersMapper;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【game_room_players(房间玩家历史记录表)】的数据库操作Service实现
* @createDate 2025-09-29 19:44:54
*/
@Repository
public class GameRoomPlayersServiceImpl extends ServiceImpl<GameRoomPlayersMapper, GameRoomPlayers>
    implements GameRoomPlayersService{

}




