package com.fushenglu.game.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.common.core.base.R;
import com.fushenglu.game.common.core.enums.OperatorType;
import com.fushenglu.game.common.web.log.annotation.Loggable;
import com.fushenglu.game.room.api.RoomService;
import com.fushenglu.game.room.api.dto.CreateRoomDTO;
import com.fushenglu.game.room.api.dto.JoinRoomDTO;
import com.fushenglu.game.room.api.dto.WebSocketTicketDTO;
import com.fushenglu.game.room.api.vo.RoomInfoVO;
import com.fushenglu.game.web.converter.ToApiConverter;
import com.fushenglu.game.web.dto.request.CreateRoomRequest;
import com.fushenglu.game.web.dto.request.JoinRoomRequest;
import com.fushenglu.game.web.dto.request.StartGameRequest;
import com.fushenglu.game.web.dto.response.JoinRoomResponse;
import com.fushenglu.game.web.dto.response.RoomInfoResponse;
import com.fushenglu.game.web.dto.response.RoomStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.fushenglu.game.system.common.core.constant.Constants.NULL_ID;

/**
 * @author MaxHang
 */
@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
@Tag(name = "房间模块", description = "房间相关接口, 加入房间等")
public class RoomController {

    private final RoomService roomService;
    private final ToApiConverter toApiConverter;


    // ==========================================================
    // =                     房间资源 (Rooms)                     =
    // ==========================================================

    @Loggable(description = "创建游戏房间", operatorType = OperatorType.INSERT)
    @Operation(summary = "创建新房间", description = "用户创建一个新的游戏房间，并自动成为房主。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @PostMapping
    public R<RoomInfoResponse> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        // 步骤 1: 从安全上下文中获取当前用户ID
        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 步骤 2: 将 Request 对象转换为 Service 层需要的 DTO 对象
        CreateRoomDTO createRoomDTO = CreateRoomDTO.builder()
                .name(request.getName())
                .creatorId(currentUserId)
                .modId(request.getModId())
                .build();

        // 步骤 3: 调用核心业务逻辑
        RoomInfoVO roomInfoVO = roomService.createRoom(createRoomDTO);

        // 步骤 4: 将 Service 返回的 DTO 转换为 Response 对象
        RoomInfoResponse response = toApiConverter.toInfoResponse(roomInfoVO);

        // 步骤 5: 返回成功的HTTP响应
        return R.ok("创建房间成功!", response);
    }

    @Operation(summary = "验证房间合法性", description = "根据房间号验证指定房间是否存在且在准备中状态。")
    @SaCheckLogin
    @GetMapping("/code/{roomCode}")
    public R<RoomStatusResponse> getRoomStatus(@NotBlank(message = "房间号不能为空") @PathVariable String roomCode) {
        // 调用 Service 层根据 roomCode 查询房间（只返回准备中的房间）
        Optional<RoomInfoVO> roomInfoOpt = roomService.getRoomByCode(roomCode);

        if (roomInfoOpt.isPresent()) {
            // 房间存在且处于准备中状态
            RoomInfoVO roomInfo = roomInfoOpt.get();
            RoomStatusResponse response = RoomStatusResponse.builder()
                    .valid(1)
                    .id(String.valueOf(roomInfo.getId()))
                    .build();
            return R.ok("房间有效", response);
        } else {
            // 房间不存在、已关闭或不在准备中状态
            RoomStatusResponse response = RoomStatusResponse.builder()
                    .valid(0)
                    .id(null)
                    .build();
            return R.ok("房间不存在或不可加入", response);
        }
    }

    @Operation(summary = "获取公共房间列表", description = "获取所有处于“准备中”状态的房间，用于大厅展示。")
    @SaCheckLogin
    @GetMapping
    public R<List<RoomInfoResponse>> getPublicRooms() {
        List<RoomInfoVO> roomDTOs = roomService.getPublicRooms();
        List<RoomInfoResponse> response = roomDTOs.stream()
                .map(toApiConverter::toInfoResponse)
                .collect(Collectors.toList());
        return R.ok("获取房间列表成功", response);
    }

    @Operation(summary = "查询指定房间的实时信息", description = "获取房间的详细信息，包括当前的在线玩家数量。")
    @SaCheckLogin
    @GetMapping("/{roomId}")
    public R<RoomInfoResponse> getRoomDetails(@NotBlank(message = "房间ID不能为空") @PathVariable String roomId) {
        // 通常这类查询接口也需要登录才能访问
        RoomInfoVO roomDetails = roomService.getRoomDetails(Long.valueOf(roomId));
        RoomInfoResponse response = toApiConverter.toInfoResponse(roomDetails);
        return R.ok("获取房间详情成功", response);
    }

    @Loggable(description = "开始游戏", operatorType = OperatorType.UPDATE)
    @Operation(summary = "开始游戏", description = "由房主调用，锁定房间并正式开始游戏。更新房间资源状态。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @PatchMapping("/{roomId}")
    public R<Void> startGame(
            @NotBlank(message = "房间ID不能为空") @PathVariable String roomId,
            @Valid @RequestBody StartGameRequest request
    ) {
        // 由于 @Pattern 注解已经保证了 action 字段的值是 "start"，
        // 这里的 if 判断可以省略
        // if (!"start".equals(request.getAction())) { ... }

        Long currentUserId = StpUtil.getLoginIdAsLong();

        roomService.startGame(Long.valueOf(roomId), currentUserId);
        return R.ok("开始游戏!");
    }

    @Loggable(description = "解散房间", operatorType = OperatorType.DELETE)
    @Operation(summary = "解散房间，结束房间", description = "由房主调用，关闭当前房间并踢出所有玩家。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @DeleteMapping("/{roomId}")
    public R<Void> closeRoom(
            @NotBlank(message = "房间ID不能为空") @PathVariable String roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        roomService.closeRoom(Long.valueOf(roomId), currentUserId);
        return R.ok("解散房间成功");
    }

    // ==========================================================
    // =                   玩家子资源 (Players)                    =
    // ==========================================================

    @Loggable(description = "加入游戏房间", operatorType = OperatorType.INSERT)
    @Operation(summary = "加入一个游戏房间", description = "在指定房间的玩家列表中，创建一条代表当前用户的记录。")
    @SaCheckLogin
    @PutMapping("/{roomId}/players/me")
    public R<JoinRoomResponse> joinRoom(
            @NotBlank(message = "房间ID不能为空") @PathVariable String roomId,
            @Valid @RequestBody JoinRoomRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 检查用户是否是 GM 或 Admin
        boolean isGmOrAdmin = StpUtil.hasRole(Constants.ROLE_GM) || StpUtil.hasRole(Constants.ROLE_ADMIN);

        // 如果不是 GM 且没有提供角色ID，抛出异常
        if (!isGmOrAdmin && (request.getCharacterId() == null || request.getCharacterId().trim().isEmpty())) {
            return R.fail("普通玩家必须提供角色ID");
        }

        // 如果是 GM 且没有提供角色ID，使用系统默认值
        Long characterId = NULL_ID;
        if (request.getCharacterId() != null && !request.getCharacterId().trim().isEmpty()) {
            characterId = Long.valueOf(request.getCharacterId());
        }

        JoinRoomDTO joinRoomDTO = JoinRoomDTO.builder()
                .userId(currentUserId)
                .characterId(characterId)
                .roomId(Long.valueOf(roomId))
                .build();

        WebSocketTicketDTO ticketDTO = roomService.requestJoinAndGetTicket(joinRoomDTO);
        JoinRoomResponse response = toApiConverter.toJoinRoomResponse(ticketDTO);

        return R.ok("加入房间成功", response);
    }

    @Loggable(description = "退出游戏房间", operatorType = OperatorType.DELETE)
    @Operation(summary = "主动退出房间", description = "可以是准备阶段退出，也可以是游戏中途主动退出。游戏中途退出后，不可重新加入。")
    @SaCheckLogin
    @DeleteMapping("/{roomId}/players/me")
    public R<Void> leaveRoom(@NotBlank(message = "房间ID不能为空") @PathVariable String roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 调用统一的业务方法
        roomService.leaveRoom(Long.valueOf(roomId), currentUserId);

        // 成功后，客户端应主动关闭 WebSocket 连接
        return R.ok("退出房间成功");
    }
}
