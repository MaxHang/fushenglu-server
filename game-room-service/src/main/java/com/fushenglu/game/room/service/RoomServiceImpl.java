package com.fushenglu.game.room.service;

import cn.hutool.core.util.RandomUtil;
import com.fushenglu.game.common.core.base.ReturnCode;
import com.fushenglu.game.common.core.exception.customize.CustomizeReturnException;
import com.fushenglu.game.common.core.util.SnowflakeIdGenerator;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.MessageQueueService;
import com.fushenglu.game.room.api.RoomService;
import com.fushenglu.game.room.api.dto.CreateRoomDTO;
import com.fushenglu.game.room.api.dto.JoinRoomDTO;
import com.fushenglu.game.room.api.dto.WebSocketTicketDTO;
import com.fushenglu.game.room.api.enums.RoomStatus;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.room.manager.persistence.GameRoomPersitence;
import com.fushenglu.game.system.common.core.dto.ChatMessageDTO;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.DisconnectUserEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author MaxHang
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RedisCache redisCache;
    private final GameRoomPersitence gameRoomPersitence;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final MessageQueueService messageQueueService; // 注入消息队列服务
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public RoomInfoVO createRoom(CreateRoomDTO createRoomDTO) {
        // 步骤 1: 持久化到 MySQL (获取主键ID)
        Long roomId = snowflakeIdGenerator.nextId(); // 使用雪花算法生成全局唯一的ID
        String roomCode = RandomUtil.randomString(6).toLowerCase();

        log.debug("[GameService] Creating room. RoomId: {}, RoomCode: {}, CreatorId: {}",
                roomId, roomCode, createRoomDTO.getCreatorId());

        // 步骤 2: 将房间核心信息直接写入 Redis (作为“单一事实来源”)
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, Object> roomData = new HashMap<>();
        roomData.put("id", String.valueOf(roomId));
        roomData.put("roomCode", roomCode);
        roomData.put("roomName", createRoomDTO.getRoomName());
        roomData.put("ownerUserId", String.valueOf(createRoomDTO.getCreatorId()));
//        roomData.put("playerCount", "0");
        roomData.put("status", RoomStatus.PREPARING.getCode().toString());
        // ... 其他需要缓存的属性

        // 1. 使用 hMSet 批量写入，并可以设置一个较长的过期时间，例如24小时，防止冷数据堆积
        redisCache.hMSet(roomKey, roomData, 24, TimeUnit.HOURS);
        // 2. 独立初始化 playerCount 字段 (使用 StringRedisTemplate)
        redisCache.hIncrBy(roomKey, "playerCount", 0); // 初始化玩家数量为0

        RoomInfoVO roomInfoVO = RoomInfoVO.builder()
                .roomId(roomId)
                .roomCode(roomCode)
                .roomName(createRoomDTO.getRoomName())
                .creatorId(createRoomDTO.getCreatorId())
                .status(RoomStatus.PREPARING.getDescription())
                .currentPlayerCount(0) // 初始玩家为0
                .build();

        // 步骤 4: 将 DTO 提交到异步持久化队列
        log.debug("[GameService] Submitting room {} to persistence queue.", roomId);
        messageQueueService.submitRoomForPersistence(roomInfoVO);

        // 步骤 5: 立即返回 DTO 给 Controller，API响应完成
        // 整个过程只涉及内存和Redis操作，非常快速
        return roomInfoVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WebSocketTicketDTO requestJoinAndGetTicket(JoinRoomDTO joinRoomDTO) {
        Long roomId = joinRoomDTO.getRoomId();
        Long userId = joinRoomDTO.getUserId();
        Long characterId = joinRoomDTO.getCharacterId();

        log.debug("[GameService] User {} attempting to join room {}", userId, roomId);

        // 步骤 1: 验证逻辑 (从 Redis 获取房间信息) ... (保持不变)
        // ...

        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        // ... (验证房间状态、密码、人数逻辑保持不变) ...

        // 步骤 2: 验证玩家是否已在房间内
        if (redisCache.sIsMember(roomPlayersKey, String.valueOf(userId))) {
            log.warn("[GameService] User {} is already in room {}. Re-issuing ticket for reconnection.", userId, roomId);
        } else {
            // 【关键修改】不再向 MySQL 写入，只在 Redis 中添加玩家
            // 这是一个非持久化的“占位”，表示玩家进入了准备区
            redisCache.sAdd(roomPlayersKey, String.valueOf(userId));
            log.info("[GameService] User {} has been added to the preparation area for room {} in Redis.", userId, roomId);

            // 还可以更新 Redis 中房间的 playerCount 字段
            redisCache.hIncrBy(RedisKeyEnum.GAME_ROOM_INFO.format(roomId), "playerCount", 1);

            // (可选) 发布一个 UserJoinedPreparationEvent 事件，用于向房间内广播“xxx进入准备区”
        }

        // 步骤 3: 所有验证通过，生成一个一次性的 ticket
        String ticket = UUID.randomUUID().toString();
        String ticketKey = RedisKeyEnum.WS_TICKET.format(ticket);


        // 步骤 4: 将 ticket 与用户信息、房间信息绑定，存入 Redis，并设置一个很短的过期时间（例如30秒）
        Map<String, Object> ticketData = new HashMap<>();
        ticketData.put("userId", String.valueOf(userId));
        ticketData.put("roomId", String.valueOf(roomId));
        redisCache.hMSet(ticketKey, ticketData, RedisKeyEnum.WS_TICKET.getTimeout(), RedisKeyEnum.WS_TICKET.getTimeUnit());

        log.debug("[GameService] Generated WebSocket ticket [{}] for UserId: {} in RoomId: {}", ticket, userId, roomId);

        // 步骤 5: 将 ticket 返回给客户端
        return WebSocketTicketDTO.builder()
                .ticket(ticket)
                .roomId(roomId)
                .userId(userId)
                .build();
    }

    /**
     * <p>
     *     <li>权限与状态校验： 需要是房主，并且房间处于就绪状态（人数足够，游戏状态必须为“准备中”）</li>
     *     <li>获取所有的玩家id 以及 他们驾驶的 角色id</li>
     *     <li>持久化到mysql</li>
     *     <li>更新房间状态为“游戏中”</li>
     *     <li>发布“游戏已开始事件，websocket监听然后向玩家推送”</li>
     * </p>
     * @param roomId 要开始的游戏房间ID
     * @param operatorId 操作者（房主）的用户ID，用于权限校验
     */
    @Override
    public void startGame(Long roomId, Long operatorId) {

    }

    /**
     * <p>
     *     <li>redis获取房间信息</li>
     *     <li>redis中的房间在线成员set移除玩家</li>
     *     <li>根据房间状态执行不同的逻辑分支
     *          <li>准备阶段离开</li>
     *          <li>游戏阶段离开/断线</li>
     *     </li>
     * </p>
     * @param roomId 要离开的房间ID
     * @param userId 离开的玩家ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务是可选的，取决于是否需要写数据库
    public void leaveRoom(Long roomId, Long userId) {
        log.info("[GameService] User {} attempting to leave room {}", userId, roomId);

        // 步骤 1: 从 Redis 获取房间的核心信息，特别是状态
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);
        if (roomData.isEmpty()) {
            log.warn("[GameService] Room {} not found in Redis while user {} trying to leave. Might be already ended.", roomId, userId);
            return; // 房间不存在，无需任何操作
        }

        int roomStatus = Integer.parseInt(roomData.getOrDefault("status", "-1"));

        // 步骤 2: 从 Redis 的房间成员 Set 中移除玩家
        // 这是一个通用操作，无论在哪个阶段离开，都应该将玩家从“在线列表”中移除
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        Long removedCount = redisCache.sRem(roomPlayersKey, String.valueOf(userId));

        if (removedCount == 0) {
            log.warn("[GameService] User {} was not in the player set for room {} upon leaving.", userId, roomId);
            // 即使不在集合中，也可能需要继续处理后续逻辑（例如房主解散房间）
        } else {
            // 如果成功移除，更新 Redis 中的玩家数量
            redisCache.hIncrBy(roomKey, "playerCount", -1);
        }

        log.debug("[WebSocket] Publishing UserDisconnectedEvent for UserId: {}, RoomId: {}", userId, roomId);
        eventPublisher.publishEvent(new DisconnectUserEvent(userId.toString(), "用户主动离开房间"));

        // 步骤 3: 【关键】根据房间状态执行不同的逻辑分支
        if (roomStatus == RoomStatus.PREPARING.getCode()) {
            // == 场景 A: 准备阶段离开 ==
            log.debug("[GameService] Room {} is in PREPARING state. Processing leave for user {}.", roomId, userId);

            // 检查离开的是否是房主
            Long ownerId = Long.valueOf(roomData.get("ownerUserId"));
            if (ownerId.equals(userId)) {
                // 如果房主离开，则解散整个房间
                disbandRoom(roomId, "房主已离开，房间已解散");
            } else {
                // 普通玩家离开，只需广播通知
//                 eventPublisher.publishEvent(new BroadcastSystemMessageEvent(this, roomId, "玩家 " + userId + " 已离开准备区"));
            }

        } else if (roomStatus == RoomStatus.IN_GAME.getCode()) {
            // == 场景 B: 游戏中离开/断线 ==
            log.debug("[GameService] Room {} is IN_GAME state. Processing disconnection for user {}.", roomId, userId);

            // (可选) 更新数据库中该玩家的状态为“已断线”
            // gameRoomPlayerMapper.updateStatus(roomId, userId, "DISCONNECTED");

            // (重要) 通知游戏状态机，某玩家已离线，以便游戏逻辑作出反应
            // gameStateMachine.onPlayerDisconnect(roomId, userId);

            // 广播“xxx已断开连接”
            // eventPublisher.publishEvent(new BroadcastSystemMessageEvent(this, roomId, "玩家 " + userId + " 已断开连接"));

            // 检查游戏是否因人数不足而无法继续
            // if (gameStateMachine.checkIfGameShouldEnd(roomId)) {
            //     endGame(roomId, "玩家离开导致游戏提前结束");
            // }
        }
        // 如果状态是 ENDED，通常不需要做任何特殊处理
    }

    @Override
    public void closeRoom(Long roomId, Long operatorId) {
        log.debug("[GameService] User {} attempting to close room {}", operatorId, roomId);

        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        // 步骤 1: 权限校验
        if (roomData.isEmpty()) {
            throw new CustomizeReturnException(ReturnCode.FAIL, "房间不存在或已关闭");
        }

        Long ownerId = Long.valueOf(roomData.get("ownerUserId"));
        // (可选) 增加管理员角色的判断
        // if (!StpUtil.hasRole("admin")) { ... }
        if (!ownerId.equals(operatorId)) {
            throw new CustomizeReturnException(ReturnCode.FAIL, "只有房主才能关闭房间");
        }

        // 步骤 2: (这是一个优化的实现，直接调用之前已有的 disbandRoom 逻辑)
        // 您之前的 leaveRoom 方法中已经包含了房主离开即解散房间的逻辑，
        // 我们可以复用或将其抽离成一个公共方法。这里我们直接调用抽离后的 disbandRoom。
        disbandRoom(roomId, "房主已关闭房间");

        log.debug("[GameService] Room {} closed successfully by owner {}.", roomId, operatorId);
    }

    @Override
    public List<RoomInfoVO> getPublicRooms() {
        log.debug("[GameService] Fetching public rooms list.");

        // 步骤 1: 使用 SCAN 命令安全地遍历所有房间的 Key
        // 避免使用 KEYS * 在生产环境中导致 Redis 阻塞
        // 假设您的 RedisCache 接口实现了 scan 方法
        Set<String> roomKeys = redisCache.scan(RedisKeyEnum.GAME_ROOM_INFO.format("*"));

        // 步骤 2: 遍历所有 Key，从 Redis 中批量获取房间信息
        // (在生产环境中，这里应该使用 Pipeline 批量获取以提升性能)
        return roomKeys.stream()
                .map(redisCache::hGetAll)
                .filter(roomData -> !roomData.isEmpty() && RoomStatus.PREPARING.getCode().toString().equals(roomData.get("status"))) // 筛选出准备中的房间
                .map(this::convertMapToRoomInfoDTO) // 将 Map 转换为 DTO
                .collect(Collectors.toList());
    }

    @Override
    public RoomInfoVO getRoomDetails(Long roomId) {
        log.debug("[GameService] Fetching details for room {}", roomId);

        // 【关键】这个查询完全基于 Redis，因此速度极快
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        if (roomData.isEmpty()) {
            throw new CustomizeReturnException(ReturnCode.FAIL, "房间已关闭");
        }

        // 调用我们已有的辅助方法来转换
        return convertMapToRoomInfoDTO(roomData);
    }

    @Override
    public void saveChatMessageAsync(ChatMessageDTO message) {

    }

    /**
     * 解散房间的私有辅助方法
     */
    private void disbandRoom(Long roomId, String reason) {
        log.info("[GameService] Disbanding room {}. Reason: {}", roomId, reason);

        // 1. (可选) 向所有剩余玩家广播解散通知
        // eventPublisher.publishEvent(new BroadcastSystemMessageEvent(this, roomId, reason));

        // 2. 主动断开所有剩余玩家的 WebSocket 连接
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        Set<String> remainingPlayerIds = redisCache.sMembers(roomPlayersKey, String.class);
        for (String playerId : remainingPlayerIds) {
            eventPublisher.publishEvent(new DisconnectUserEvent(playerId, reason));
        }

        // 3. 清理 Redis 中的所有相关数据
        redisCache.delete(RedisKeyEnum.GAME_ROOM_INFO.format(roomId));
        redisCache.delete(roomPlayersKey);

        // 4. (可选) 更新数据库中房间的状态为“已解散”
        // gameRoomMapper.updateStatus(roomId, "DISBANDED");
    }

    /**
     * 辅助方法：将 Redis Hash Map 转换为 RoomInfoDTO
     */
    private RoomInfoVO convertMapToRoomInfoDTO(Map<String, String> roomData) {
        if (roomData == null || roomData.isEmpty()) {
            return null;
        }
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomData.get("id"));
        long playerCount = redisCache.sCard(roomPlayersKey);

        return RoomInfoVO.builder()
                .roomId(Long.valueOf(roomData.get("id")))
                .roomCode(roomData.get("roomCode"))
                .roomName(roomData.get("roomName"))
                .creatorId(Long.valueOf(roomData.get("ownerUserId")))
                .status(RoomStatus.PREPARING.getCode().toString()) // 因为我们只查询了准备中的房间
                .currentPlayerCount((int) playerCount)
                .build();
    }
}
