package com.fushenglu.game.room.service;

import cn.hutool.core.util.RandomUtil;
import com.fushenglu.game.common.core.base.ReturnCode;
import com.fushenglu.game.common.core.exception.customize.CustomizeReturnException;
import com.fushenglu.game.common.core.util.SnowflakeIdGenerator;
import com.fushenglu.game.component.redis.cache.RedisCache;
import com.fushenglu.game.room.api.RoomService;
import com.fushenglu.game.room.api.dto.CreateRoomDTO;
import com.fushenglu.game.room.api.dto.JoinRoomDTO;
import com.fushenglu.game.room.api.dto.WebSocketTicketDTO;
import com.fushenglu.game.room.api.enums.RoomStatus;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.room.api.vo.RoomPlayerVO;
import com.fushenglu.game.room.manager.entity.GameRoomPlayers;
import com.fushenglu.game.room.manager.entity.GameRooms;
import com.fushenglu.game.room.manager.persistence.GameRoomPersistence;
import com.fushenglu.game.room.manager.persistence.GameRoomPlayersService;
import com.fushenglu.game.system.common.core.constant.Constants;
import com.fushenglu.game.system.common.core.constant.RoomRedisConstants;
import com.fushenglu.game.system.common.core.enums.RedisKeyEnum;
import com.fushenglu.game.system.common.core.event.DisconnectUserEvent;
import com.fushenglu.game.usercharacter.api.UserCharacterService;
import com.fushenglu.game.usercharacter.api.vo.CharacterInfoVO;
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
    private final GameRoomPersistence gameRoomPersistence;
    private final GameRoomPlayersService gameRoomPlayersService;
    private final UserCharacterService userCharacterService;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomInfoVO createRoom(CreateRoomDTO createRoomDTO) {
        // 步骤 1: 生成房间ID
        Long roomId = snowflakeIdGenerator.nextId(); // 使用雪花算法生成全局唯一的ID
        Date now = new Date();

        // 步骤 2: 生成唯一的房间代码（确保不重复）
        String roomCode = generateUniqueRoomCode();

        log.debug("[RoomService] Creating room. RoomId: {}, RoomCode: {}, CreatorId: {}",
                roomId, roomCode, createRoomDTO.getCreatorId());

        // 步骤 3: 同步持久化到数据库
        GameRooms gameRoom = new GameRooms();
        gameRoom.setId(roomId);
        gameRoom.setModId(createRoomDTO.getModId());
        gameRoom.setRoomCode(roomCode);
        gameRoom.setRoomName(createRoomDTO.getName());
        gameRoom.setCreatorId(createRoomDTO.getCreatorId());
        gameRoom.setStatus(RoomStatus.PREPARING.getCode());
        gameRoom.setCreatedAt(now);
        gameRoom.setUpdatedAt(now);

        boolean saved = gameRoomPersistence.save(gameRoom);
        if (!saved) {
            log.error("[RoomService] Failed to persist room {} to database", roomId);
            throw new CustomizeReturnException(ReturnCode.FAIL, "创建房间失败");
        }

        log.debug("[RoomService] Room {} successfully persisted to database", roomId);

        // 步骤 3: 将房间信息写入 Redis 缓存
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, Object> roomData = new HashMap<>();
        roomData.put(RoomRedisConstants.FIELD_ID, String.valueOf(roomId));
        roomData.put(RoomRedisConstants.FIELD_MOD_ID, String.valueOf(createRoomDTO.getModId()));
        roomData.put(RoomRedisConstants.FIELD_ROOM_CODE, roomCode);
        roomData.put(RoomRedisConstants.FIELD_ROOM_NAME, createRoomDTO.getName());
        roomData.put(RoomRedisConstants.FIELD_OWNER_USER_ID, String.valueOf(createRoomDTO.getCreatorId()));
        roomData.put(RoomRedisConstants.FIELD_STATUS, RoomStatus.PREPARING.getCode().toString());

        // 使用 hMSet 批量写入，设置24小时过期时间
        redisCache.hMSet(roomKey, roomData, 24, TimeUnit.HOURS);
        // 独立初始化 playerCount 字段
        redisCache.hIncrBy(roomKey, RoomRedisConstants.FIELD_PLAYER_COUNT, 0);

        log.debug("[RoomService] Room {} cached to Redis", roomId);

        // 步骤 4: 构建并返回 VO
        RoomInfoVO roomInfoVO = RoomInfoVO.builder()
                .id(roomId)
                .modId(createRoomDTO.getModId())
                .roomCode(roomCode)
                .name(createRoomDTO.getName())
                .creatorId(createRoomDTO.getCreatorId())
                .status(RoomStatus.PREPARING.getCode())
                .currentPlayerCount(0) // 初始玩家为0
                .build();

        log.info("[RoomService] Room {} created successfully", roomId);
        return roomInfoVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WebSocketTicketDTO requestJoinAndGetTicket(JoinRoomDTO joinRoomDTO) {
        Long roomId = joinRoomDTO.getRoomId();
        Long userId = joinRoomDTO.getUserId();
        Long characterId = joinRoomDTO.getCharacterId();

        log.debug("[RoomService] User {} attempting to join room {}", userId, roomId);

        // 步骤 1: 验证房间是否存在（优先从 Redis 验证）
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        // 如果 Redis 中不存在，尝试从 MySQL 加载（容灾处理）
        if (roomData.isEmpty()) {
            log.warn("[RoomService] Room {} not found in Redis, attempting to load from MySQL", roomId);
            GameRooms gameRoom = gameRoomPersistence.getById(roomId);
            if (gameRoom == null || gameRoom.getStatus().equals(RoomStatus.ENDED.getCode())) {
                log.error("[RoomService] Room {} not found or already ended", roomId);
                throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST, "房间不存在或已结束");
            }

            // 重新加载到 Redis
            Map<String, Object> roomDataToCache = new HashMap<>();
            roomDataToCache.put(RoomRedisConstants.FIELD_ID, String.valueOf(gameRoom.getId()));
            roomDataToCache.put(RoomRedisConstants.FIELD_ROOM_CODE, gameRoom.getRoomCode());
            roomDataToCache.put(RoomRedisConstants.FIELD_ROOM_NAME, gameRoom.getRoomName());
            roomDataToCache.put(RoomRedisConstants.FIELD_OWNER_USER_ID, String.valueOf(gameRoom.getCreatorId()));
            roomDataToCache.put(RoomRedisConstants.FIELD_STATUS, gameRoom.getStatus().toString());
            redisCache.hMSet(roomKey, roomDataToCache, 24, TimeUnit.HOURS);
            redisCache.hIncrBy(roomKey, RoomRedisConstants.FIELD_PLAYER_COUNT, 0);

            // Re-fetch as Map<String, String> for consistent usage
            roomData = redisCache.hGetAll(roomKey);
        }

        // 提前计算房间状态
        int roomStatus = Integer.parseInt(
                roomData.getOrDefault(RoomRedisConstants.FIELD_STATUS, Constants.DEFAULT_ROOM_STATUS));

        // 房间玩家集合 key
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        String userIdStr = String.valueOf(userId);
        boolean alreadyInRoom = redisCache.sIsMember(roomPlayersKey, userIdStr);

        // 根据房间状态 + 是否在房间的组合来决定行为
        if (roomStatus == RoomStatus.PREPARING.getCode()) {
            // ====== 场景 A: 房间在"准备中"状态 ======
            if (!alreadyInRoom) {
                // 首次加入：执行完整的加入逻辑（校验角色、写入Redis等）

                // 步骤 5/6: 验证角色（如果提供了角色ID）
                String characterName;
                if (!Objects.equals(characterId, Constants.NULL_ID)) {
                    CharacterInfoVO characterInfo = userCharacterService.validateAndLoad(characterId, userId);
                    characterName = characterInfo.getName();
                } else {
                    // GM 没有角色，使用特殊标识
                    characterName = Constants.GM_CHARACTER_NAME;
                }

                // 步骤 7: 只存储到 Redis（准备阶段不持久化到MySQL）
                redisCache.sAdd(roomPlayersKey, userIdStr);
                redisCache.hIncrBy(roomKey, RoomRedisConstants.FIELD_PLAYER_COUNT, 1);

                // 存储 userId -> characterName 映射（用于消息系统）
                String roomCharactersKey = RedisKeyEnum.GAME_ROOM_CHARACTERS.format(roomId);
                redisCache.hSet(roomCharactersKey, userIdStr, characterName);

                // 存储 userId -> characterId 映射（用于游戏开始时持久化）
                String roomCharacterIdsKey = RedisKeyEnum.GAME_ROOM_CHARACTER_IDS.format(roomId);
                redisCache.hSet(roomCharacterIdsKey, userIdStr, String.valueOf(characterId));

                log.info("[RoomService] User {} (character: {}) has successfully joined room {} in Redis (not persisted yet).",
                        userId, characterName, roomId);

                // (可选) 发布一个 UserJoinedPreparationEvent 事件
                // eventPublisher.publishEvent(new UserJoinedPreparationEvent(roomId, userId, characterName));
            } else {
                // 准备阶段重连：玩家已在房间内，只需要重新签发 ticket
                log.debug("[RoomService] User {} is already in PREPARING room {}, issuing reconnection ticket.",
                        userId, roomId);
            }
        } else if (roomStatus == RoomStatus.IN_GAME.getCode()) {
            // ====== 场景 B: 房间在"游戏中"状态 ======
            if (!alreadyInRoom) {
                // 新玩家尝试在游戏中途加入 -> 禁止
                log.warn("[RoomService] Room {} is IN_GAME and user {} is not in player set. Reject join.",
                        roomId, userId);
                throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "游戏已开始，无法加入房间");
            }
            // 老玩家断线重连：允许重新签发 ticket
            log.debug("[RoomService] User {} is in IN_GAME room {}, issuing reconnection ticket.",
                    userId, roomId);
        } else {
            // ====== 场景 C: 其他状态（如 ENDED） ======
            log.warn("[RoomService] Room {} is in invalid state {} for joining", roomId, roomStatus);
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "房间已关闭");
        }

        // 步骤 9: 生成一次性的 WebSocket ticket（首次加入或重连都共用这一段逻辑）
        String ticket = UUID.randomUUID().toString();
        String ticketKey = RedisKeyEnum.WS_TICKET.format(ticket);

        // 步骤 10: 将 ticket 与用户信息、房间信息绑定，存入 Redis，并设置短过期时间
        Map<String, Object> ticketData = new HashMap<>();
        ticketData.put(Constants.TICKET_FIELD_USER_ID, userIdStr);
        ticketData.put(Constants.TICKET_FIELD_ROOM_ID, String.valueOf(roomId));
        ticketData.put(Constants.TICKET_FIELD_CHARACTER_ID, String.valueOf(characterId));
        redisCache.hMSet(ticketKey, ticketData,
                RedisKeyEnum.WS_TICKET.getTimeout(),
                RedisKeyEnum.WS_TICKET.getTimeUnit());

        log.debug("[RoomService] Generated WebSocket ticket [{}] for UserId: {} in RoomId: {}", ticket, userId, roomId);

        // 步骤 11: 返回 ticket 给客户端
        return WebSocketTicketDTO.builder()
                .ticket(ticket)
                .roomId(roomId)
                .userId(userId)
                .characterId(characterId)
                .build();
    }

    /**
     * <p>
     *     <li>权限与状态校验： 需要是房主，并且房间处于就绪状态（人数足够，游戏状态必须为"准备中"）</li>
     *     <li>获取所有的玩家id 以及 他们驾驶的 角色id</li>
     *     <li>持久化到mysql</li>
     *     <li>更新房间状态为"游戏中"</li>
     *     <li>发布"游戏已开始事件，websocket监听然后向玩家推送"</li>
     * </p>
     * @param roomId 要开始的游戏房间ID
     * @param operatorId 操作者（房主）的用户ID，用于权限校验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startGame(Long roomId, Long operatorId) {
        log.info("[RoomService] User {} attempting to start game for room {}", operatorId, roomId);

        // 步骤 1: 从 Redis 获取房间信息并进行权限与状态校验
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        if (roomData.isEmpty()) {
            log.error("[RoomService] Room {} not found in Redis", roomId);
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST, "房间不存在");
        }

        // 权限校验：验证是否是房主
        Long ownerId = Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID));
        if (!ownerId.equals(operatorId)) {
            log.error("[RoomService] User {} is not the owner of room {}", operatorId, roomId);
            throw new CustomizeReturnException(ReturnCode.ACCESS_UNAUTHORIZED, "只有房主可以开始游戏");
        }

        // 状态校验：验证房间是否在准备中
        int roomStatus = Integer.parseInt(roomData.getOrDefault(RoomRedisConstants.FIELD_STATUS, Constants.DEFAULT_ROOM_STATUS));
        if (roomStatus != RoomStatus.PREPARING.getCode()) {
            log.error("[RoomService] Room {} is not in PREPARING state (current: {})", roomId, roomStatus);
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "房间状态不正确，无法开始游戏");
        }

        // 步骤 2: 获取房间内所有玩家
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        Set<String> userIds = redisCache.sMembers(roomPlayersKey, String.class);

        if (userIds.isEmpty()) {
            log.error("[RoomService] Room {} has no players", roomId);
            throw new CustomizeReturnException(ReturnCode.PARAMETER_VALIDATION_FAILED, "房间没有玩家");
        }

        // 步骤 3: 获取角色ID映射
        String roomCharacterIdsKey = RedisKeyEnum.GAME_ROOM_CHARACTER_IDS.format(roomId);
        Map<String, String> characterIdMap = redisCache.hGetAll(roomCharacterIdsKey);

        // 步骤 4: 批量持久化玩家记录到MySQL
        List<GameRoomPlayers> playerRecords = new ArrayList<>();
        Date now = new Date();

        for (String userIdStr : userIds) {
            GameRoomPlayers player =
                new GameRoomPlayers();
            player.setId(snowflakeIdGenerator.nextId());
            player.setRoomId(roomId);
            player.setUserId(Long.valueOf(userIdStr));

            // 获取角色ID（GM可能为null）
            String characterIdStr = characterIdMap.get(userIdStr);
            if (characterIdStr != null && !characterIdStr.trim().isEmpty()) {
                try {
                    Long characterId = Long.valueOf(characterIdStr);
                    // 检查是否是空ID标识
                    if (!characterId.equals(Constants.NULL_ID)) {
                        player.setUserCharacterId(characterId);
                    } else {
                        player.setUserCharacterId(Constants.NULL_ID);
                    }
                } catch (NumberFormatException e) {
                    log.warn("[RoomService] Invalid characterId format for user {}: {}, using NULL_ID",
                            userIdStr, characterIdStr);
                    player.setUserCharacterId(Constants.NULL_ID);
                }
            } else {
                player.setUserCharacterId(Constants.NULL_ID);
            }

            player.setJoinedAt(now);
            playerRecords.add(player);
        }

        // 批量保存玩家记录
        boolean saved = gameRoomPlayersService.saveBatch(playerRecords);
        if (!saved) {
            log.error("[RoomService] Failed to persist player records for room {}", roomId);
            throw new CustomizeReturnException(ReturnCode.FAIL, "保存房间玩家失败");
        }

        log.info("[RoomService] Persisted {} player records for room {}", playerRecords.size(), roomId);

        // 步骤 5: 更新数据库中的房间状态为"游戏中"
        GameRooms gameRoom = gameRoomPersistence.getById(roomId);
        if (gameRoom == null) {
            log.error("[RoomService] Room {} not found in database", roomId);
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST, "房间不存在");
        }

        gameRoom.setStatus(RoomStatus.IN_GAME.getCode());
        gameRoom.setUpdatedAt(now);
        boolean updated = gameRoomPersistence.updateById(gameRoom);
        if (!updated) {
            log.error("[RoomService] Failed to update room {} status to IN_GAME", roomId);
            throw new CustomizeReturnException(ReturnCode.FAIL, "更新房间状态失败");
        }

        // 步骤 6: 更新Redis中的房间状态
        redisCache.hSet(roomKey,
                RoomRedisConstants.FIELD_STATUS,
                String.valueOf(RoomStatus.IN_GAME.getCode()));

        // 步骤 7: 发布"游戏已开始"事件
        // TODO: 定义并发布 GameStartedEvent
        // eventPublisher.publishEvent(new GameStartedEvent(roomId, userIds));

        log.info("[RoomService] Game started successfully for room {}. {} players in game.",
                roomId, userIds.size());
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
        log.info("[RoomService] User {} attempting to leave room {}", userId, roomId);

        // 步骤 1: 从 Redis 获取房间的核心信息，特别是状态
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);
        if (roomData.isEmpty()) {
            log.warn("[RoomService] Room {} not found in Redis while user {} trying to leave. Might be already ended.", roomId, userId);
            return;
        }

        int roomStatus = Integer.parseInt(roomData.getOrDefault(RoomRedisConstants.FIELD_STATUS, Constants.DEFAULT_ROOM_STATUS));

        // 步骤 2: 从 Redis 的房间成员 Set 中移除玩家（业务层数据）
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        long removedCount = redisCache.sRem(roomPlayersKey, String.valueOf(userId));

        if (removedCount == 0) {
            log.warn("[RoomService] User {} was not in the player set for room {} upon leaving.", userId, roomId);
        } else {
            // 如果成功移除，更新 Redis 中的玩家数量
            redisCache.hIncrBy(roomKey, RoomRedisConstants.FIELD_PLAYER_COUNT, -1);

            // 清理角色名称映射
            String roomCharactersKey = RedisKeyEnum.GAME_ROOM_CHARACTERS.format(roomId);
            redisCache.hDel(roomCharactersKey, String.valueOf(userId));

            // 清理角色ID映射
            String roomCharacterIdsKey = RedisKeyEnum.GAME_ROOM_CHARACTER_IDS.format(roomId);
            redisCache.hDel(roomCharacterIdsKey, String.valueOf(userId));

            log.debug("[RoomService] Cleaned up player {} data from room {}", userId, roomId);
        }

        // ✅ 新增：同时清理在线状态（连接层数据）
        String roomOnlinePlayersKey = RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId);
        redisCache.sRem(roomOnlinePlayersKey, String.valueOf(userId));
        log.debug("[RoomService] Removed user {} from online players set of room {}", userId, roomId);

        // 发布断线事件，通知 WebSocket 层关闭连接
        log.debug("[RoomService] Publishing DisconnectUserEvent for UserId: {}, RoomId: {}", userId, roomId);
        eventPublisher.publishEvent(new DisconnectUserEvent(userId.toString(), "用户主动离开房间"));

        // 步骤 3: 【关键】根据房间状态执行不同的逻辑分支
        if (roomStatus == RoomStatus.PREPARING.getCode()) {
            // == 场景 A: 准备阶段离开 ==
            log.debug("[RoomService] Room {} is in PREPARING state. Processing leave for user {}.", roomId, userId);

            // 检查离开的是否是房主
            Long ownerId = Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID));
            if (ownerId.equals(userId)) {
                // 如果房主离开，则解散整个房间
                disbandRoom(roomId, "房主已离开，房间已解散");
            } else {
                // 普通玩家离开，只需广播通知
//                 eventPublisher.publishEvent(new BroadcastSystemMessageEvent(this, roomId, "玩家 " + userId + " 已离开准备区"));
            }

        } else if (roomStatus == RoomStatus.IN_GAME.getCode()) {
            // == 场景 B: 游戏中离开/断线 ==
            log.debug("[RoomService] Room {} is IN_GAME state. Processing disconnection for user {}.", roomId, userId);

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
        log.debug("[RoomService] User {} attempting to close room {}", operatorId, roomId);

        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        // 步骤 1: 权限校验
        if (roomData.isEmpty()) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST, "房间不存在或已结束");
        }

        Long ownerId = Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID));

        if (!ownerId.equals(operatorId)) {
            throw new CustomizeReturnException(ReturnCode.ACCESS_UNAUTHORIZED, "只有房主才能关闭房间");
        }

        // 步骤 2: (这是一个优化的实现，直接调用之前已有的 disbandRoom 逻辑)
        // 您之前的 leaveRoom 方法中已经包含了房主离开即解散房间的逻辑，
        // 我们可以复用或将其抽离成一个公共方法。这里我们直接调用抽离后的 disbandRoom。
        disbandRoom(roomId, "房主已关闭房间");

        log.debug("[RoomService] Room {} closed successfully by owner {}.", roomId, operatorId);
    }

    @Override
    public List<RoomInfoVO> getPublicRooms() {
        log.debug("[RoomService] Fetching public rooms list.");

        // 步骤 1: 使用 SCAN 命令安全地遍历所有房间的 Key
        // 避免使用 KEYS * 在生产环境中导致 Redis 阻塞
        // 假设您的 RedisCache 接口实现了 scan 方法
        Set<String> roomKeys = redisCache.scan(RedisKeyEnum.GAME_ROOM_INFO.format("*"));

        // 步骤 2: 遍历所有 Key，从 Redis 中批量获取房间信息
        // (在生产环境中，这里应该使用 Pipeline 批量获取以提升性能)
        return roomKeys.stream()
                .map(redisCache::hGetAll)
                .filter(roomData -> !roomData.isEmpty()
                        && RoomStatus.PREPARING.getCode().toString().equals(roomData.get(RoomRedisConstants.FIELD_STATUS)))
                .map(this::convertMapToRoomInfoDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RoomInfoVO getRoomDetails(Long roomId) {
        log.debug("[RoomService] Fetching details for room {}", roomId);

        // 步骤 1: 从 Redis 获取房间基本信息
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        if (roomData.isEmpty()) {
            throw new CustomizeReturnException(ReturnCode.DATA_DOES_NOT_EXIST, "房间已关闭");
        }

        // 步骤 2: 获取房间内所有玩家的 userId
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        Set<String> userIds = redisCache.sMembers(roomPlayersKey, String.class);

        // 步骤 3: 高效批量获取玩家角色信息
        List<RoomPlayerVO> players = new ArrayList<>();

        if (!userIds.isEmpty()) {
            // 获取房主ID
            Long ownerUserId = Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID));

            // 批量获取角色名称映射（一次 Redis 调用）
            String roomCharactersKey = RedisKeyEnum.GAME_ROOM_CHARACTERS.format(roomId);
            Map<String, String> characterNames = redisCache.hGetAll(roomCharactersKey);

            // 批量获取角色ID映射（一次 Redis 调用）
            String roomCharacterIdsKey = RedisKeyEnum.GAME_ROOM_CHARACTER_IDS.format(roomId);
            Map<String, String> characterIds = redisCache.hGetAll(roomCharacterIdsKey);

            // 构建玩家列表
            for (String userIdStr : userIds) {
                Long userId = Long.valueOf(userIdStr);
                String characterName = characterNames.get(userIdStr);
                String characterIdStr = characterIds.get(userIdStr);
                Long characterId = characterIdStr != null ? Long.valueOf(characterIdStr) : null;


                RoomPlayerVO player = RoomPlayerVO.builder()
                        .userId(userId)
                        .characterId(characterId)
                        .characterName(characterName != null ? characterName : "用户" + userId)
                        .isCreator(userId.equals(ownerUserId))
                        .build();

                players.add(player);
            }

            // 排序：房主优先，然后按userId
            players.sort((p1, p2) -> {
                if (p1.getIsCreator() && !p2.getIsCreator()) return -1;
                if (!p1.getIsCreator() && p2.getIsCreator()) return 1;
                return p1.getUserId().compareTo(p2.getUserId());
            });
        }

        // 步骤 4: 构建返回结果
        return RoomInfoVO.builder()
                .id(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_ID)))
                .modId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_MOD_ID)))
                .roomCode(roomData.get(RoomRedisConstants.FIELD_ROOM_CODE))
                .name(roomData.get(RoomRedisConstants.FIELD_ROOM_NAME))
                .creatorId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID)))
                .status(Integer.valueOf(roomData.get(RoomRedisConstants.FIELD_STATUS)))
                .currentPlayerCount(players.size())
                .players(players)
                .build();
    }

    @Override
    public Optional<RoomInfoVO> getRoomByCode(String roomCode) {
        log.debug("[RoomService] Fetching room by code: {}", roomCode);

        // 步骤 1: 先从 MySQL 查询房间（roomCode 有索引，查询快速）
        GameRooms gameRoom = gameRoomPersistence.lambdaQuery()
                .eq(GameRooms::getRoomCode, roomCode)
                .one();

        if (gameRoom == null) {
            log.debug("[RoomService] Room not found with code: {}", roomCode);
            return Optional.empty();
        }

        Long roomId = gameRoom.getId();

        // 步骤 2: 检查房间是否在 Redis 中（是否活跃）
        String roomKey = RedisKeyEnum.GAME_ROOM_INFO.format(roomId);
        Map<String, String> roomData = redisCache.hGetAll(roomKey);

        if (roomData.isEmpty()) {
            // 房间在数据库中但不在 Redis 中，说明已关闭或已结束
            log.debug("[RoomService] Room {} exists in DB but not active in Redis", roomId);
            return Optional.empty();
        }

        // 步骤 3: 验证房间状态（只有准备中的房间才有效，可以加入）
        int roomStatus = Integer.parseInt(roomData.getOrDefault(RoomRedisConstants.FIELD_STATUS, Constants.DEFAULT_ROOM_STATUS));
        if (roomStatus != RoomStatus.PREPARING.getCode()) {
            log.debug("[RoomService] Room {} is not in PREPARING state (current: {}), not valid for joining", roomId, roomStatus);
            return Optional.empty();
        }

        // 步骤 4: 返回基本信息（不需要玩家列表，提升性能）
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        long playerCount = redisCache.sCard(roomPlayersKey);

        RoomInfoVO roomInfo = RoomInfoVO.builder()
                .id(roomId)
                .modId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_MOD_ID)))
                .roomCode(roomData.get(RoomRedisConstants.FIELD_ROOM_CODE))
                .name(roomData.get(RoomRedisConstants.FIELD_ROOM_NAME))
                .creatorId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID)))
                .status(Integer.valueOf(roomData.get(RoomRedisConstants.FIELD_STATUS)))
                .currentPlayerCount((int) playerCount)
                .players(null) // 不返回玩家列表，节省性能
                .build();

        return Optional.of(roomInfo);
    }

    /**
     * 解散房间的私有辅助方法
     * 
     * <p>执行完整的房间清理流程：</p>
     * <ul>
     *   <li>断开所有玩家的 WebSocket 连接</li>
     *   <li>清理所有 Redis 数据（包括在线状态）</li>
     *   <li>更新数据库状态为 ENDED</li>
     * </ul>
     * 
     * @param roomId 要解散的房间ID
     * @param reason 解散原因（用于通知玩家）
     */
    private void disbandRoom(Long roomId, String reason) {
        log.info("[RoomService] Disbanding room {}. Reason: {}", roomId, reason);

        // 步骤 1: 主动断开所有剩余玩家的 WebSocket 连接
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomId);
        Set<String> remainingPlayerIds = redisCache.sMembers(roomPlayersKey, String.class);
        
        log.debug("[RoomService] Disconnecting {} players from room {}", remainingPlayerIds.size(), roomId);
        for (String playerId : remainingPlayerIds) {
            eventPublisher.publishEvent(new DisconnectUserEvent(playerId, reason));
        }

        // 步骤 2: 清理 Redis 中的所有相关数据
        log.debug("[RoomService] Cleaning up Redis data for room {}", roomId);
        
        // 2.1 房间核心信息
        redisCache.delete(RedisKeyEnum.GAME_ROOM_INFO.format(roomId));
        
        // 2.2 玩家相关数据
        redisCache.delete(roomPlayersKey); // 房间成员集合
        redisCache.delete(RedisKeyEnum.GAME_ROOM_ONLINE_PLAYERS.format(roomId)); // ✅ 在线玩家集合
        redisCache.delete(RedisKeyEnum.GAME_ROOM_CHARACTERS.format(roomId)); // 角色名称映射
        redisCache.delete(RedisKeyEnum.GAME_ROOM_CHARACTER_IDS.format(roomId)); // 角色ID映射
        
        // 2.3 清理可能存在的断线时间戳（如果有玩家断线）
        // 注意：由于 GAME_ROOM_DISCONNECT_TIME 的 key 格式是 game:room:{roomId}:disconnect:{userId}
        // 需要扫描并删除所有相关的断线记录
        String disconnectKeyPattern = "game:room:" + roomId + ":disconnect:*";
        Set<String> disconnectKeys = redisCache.scan(disconnectKeyPattern);
        if (!disconnectKeys.isEmpty()) {
            log.debug("[RoomService] Cleaning up {} disconnect timestamps for room {}", disconnectKeys.size(), roomId);
            disconnectKeys.forEach(redisCache::delete);
        }

        // 步骤 3: 更新数据库中房间的状态为 ENDED
        try {
            GameRooms gameRoom = gameRoomPersistence.getById(roomId);
            if (gameRoom != null) {
                gameRoom.setStatus(RoomStatus.ENDED.getCode());
                gameRoom.setUpdatedAt(new Date());
                boolean updated = gameRoomPersistence.updateById(gameRoom);
                
                if (updated) {
                    log.info("[RoomService] Room {} status updated to ENDED in database", roomId);
                } else {
                    log.warn("[RoomService] Failed to update room {} status in database", roomId);
                }
            } else {
                log.warn("[RoomService] Room {} not found in database, skip status update", roomId);
            }
        } catch (Exception e) {
            // 数据库更新失败不影响 Redis 清理，记录日志即可
            log.error("[RoomService] Error updating room {} status in database: {}", roomId, e.getMessage(), e);
        }

        log.info("[RoomService] Room {} disbanded successfully. All data cleaned up.", roomId);
    }

    /**
     * 辅助方法：将 Redis Hash Map 转换为 RoomInfoDTO
     */
    private RoomInfoVO convertMapToRoomInfoDTO(Map<String, String> roomData) {
        if (roomData == null || roomData.isEmpty()) {
            return null;
        }
        String roomPlayersKey = RedisKeyEnum.GAME_ROOM_PLAYERS.format(roomData.get(RoomRedisConstants.FIELD_ID));
        long playerCount = redisCache.sCard(roomPlayersKey);

        return RoomInfoVO.builder()
                .id(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_ID)))
                .modId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_MOD_ID)))
                .roomCode(roomData.get(RoomRedisConstants.FIELD_ROOM_CODE))
                .name(roomData.get(RoomRedisConstants.FIELD_ROOM_NAME))
                .creatorId(Long.valueOf(roomData.get(RoomRedisConstants.FIELD_OWNER_USER_ID)))
                .status(Integer.valueOf(roomData.get(RoomRedisConstants.FIELD_STATUS)))
                .currentPlayerCount((int) playerCount)
                .build();
    }

    /**
     * 生成唯一的房间代码
     * 通过检查数据库确保代码不重复
     *
     * 注意：由于创建房间时MySQL和Redis是在同一个事务中同步写入的，
     * 因此只需要检查MySQL即可保证唯一性。
     *
     * @return 唯一的6位小写字母房间代码
     * @throws CustomizeReturnException 如果重试10次仍无法生成唯一代码
     */
    private String generateUniqueRoomCode() {
        int maxRetries = 10;

        for (int i = 0; i < maxRetries; i++) {
            // 生成6位随机小写字母
            String roomCode = RandomUtil.randomString(6).toLowerCase();

            // 检查数据库中是否已存在（检查所有状态的房间）
            long count = gameRoomPersistence.lambdaQuery()
                    .eq(GameRooms::getRoomCode, roomCode)
                    .count();

            if (count > 0) {
                log.debug("[RoomService] RoomCode {} already exists in database, retrying... (attempt {}/{})",
                        roomCode, i + 1, maxRetries);
                continue;
            }

            // 代码唯一，返回
            log.debug("[RoomService] Generated unique roomCode: {} (attempt {}/{})", roomCode, i + 1, maxRetries);
            return roomCode;
        }

        // 重试次数用尽，抛出异常
        log.error("[RoomService] Failed to generate unique roomCode after {} attempts", maxRetries);
        throw new CustomizeReturnException(ReturnCode.FAIL, "生成房间代码失败，请重试");
    }
}
