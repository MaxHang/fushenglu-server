package com.fushenglu.game.room.api;

import com.fushenglu.game.room.api.dto.CreateRoomDTO;
import com.fushenglu.game.room.api.dto.JoinRoomDTO;
import com.fushenglu.game.room.api.dto.WebSocketTicketDTO;
import com.fushenglu.game.room.api.vo.RoomInfoVO;

import java.util.List;
import java.util.Optional;

/**
 * @author MaxHang
 */
public interface RoomService {

    /**
     * 创建一个新房间
     * @param createRoomDTO 包含创建房间所需信息的DTO
     * @return 创建成功后的房间信息DTO
     */
    RoomInfoVO createRoom(CreateRoomDTO createRoomDTO);

    /**
     * 处理用户加入房间的请求，并返回一个一次性的 WebSocket 连接票据。
     * @param joinRoomDTO 包含房间ID、用户ID和密码的DTO
     * @return 包含一次性票据的DTO
     */
    WebSocketTicketDTO requestJoinAndGetTicket(JoinRoomDTO joinRoomDTO);

    /**
     * 房主开始游戏。
     * 这是一个关键的原子操作，会锁定房间、分配角色并持久化。
     *
     * @param roomId 要开始的游戏房间ID
     * @param operatorId 操作者（房主）的用户ID，用于权限校验
     */
    void startGame(Long roomId, Long operatorId);

    /**
     * 处理玩家离开房间的逻辑。
     * 该方法会根据房间当前的状态（准备中/游戏中）执行不同的操作。
     *
     * @param roomId 要离开的房间ID
     * @param userId 离开的玩家ID
     */
    void leaveRoom(Long roomId, Long userId);

    /**
     * 关闭/解散一个游戏房间。
     * 只有房主或管理员有权执行此操作。
     *
     * @param roomId 要关闭的房间ID
     * @param operatorId 操作者的用户ID，用于权限校验
     */
    void closeRoom(Long roomId, Long operatorId);

    /**
     * 获取所有处于“准备中”状态的在线房间列表。
     * 用于大厅展示。
     *
     * @return 房间信息DTO列表
     */
    List<RoomInfoVO> getPublicRooms();

    /**
     * 获取指定房间的详细信息，包括实时玩家数量。
     * 这是一个高性能的接口，只查询 Redis。
     *
     * @param roomId 房间ID
     * @return 房间信息DTO
     */
    RoomInfoVO getRoomDetails(Long roomId);

    /**
     * 根据房间代码获取房间信息
     * 用于验证房间代码是否有效（只有准备中的房间才有效）
     *
     * @param roomCode 房间代码（6位小写字母）
     * @return 房间信息DTO的Optional包装，如果房间不存在、已关闭或不在准备中状态则返回Optional.empty()
     */
    Optional<RoomInfoVO> getRoomByCode(String roomCode);
}
