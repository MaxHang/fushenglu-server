package com.fushenglu.game.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.common.core.base.R;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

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

    @Operation(summary = "创建新房间", description = "用户创建一个新的游戏房间，并自动成为房主。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @PostMapping
    public R<RoomInfoResponse> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        // 步骤 1: 从安全上下文中获取当前用户ID
        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 步骤 2: 将 Request 对象转换为 Service 层需要的 DTO 对象
        CreateRoomDTO createRoomDTO = CreateRoomDTO.builder()
                .roomName(request.getRoomName())
                .creatorId(currentUserId)
                .build();

        // 步骤 3: 调用核心业务逻辑
        RoomInfoVO roomInfoVO = roomService.createRoom(createRoomDTO);

        // 步骤 4: 将 Service 返回的 DTO 转换为 Response 对象
        RoomInfoResponse response = toApiConverter.toInfoResponse(roomInfoVO);

        // 步骤 5: 返回成功的HTTP响应
        return R.ok("创建房间成功!", response);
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

    @Operation(summary = "关闭/解散房间", description = "由房主调用，关闭当前房间并踢出所有玩家。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @DeleteMapping("/{roomId}")
    public R<Void> closeRoom(@NotBlank(message = "房间ID不能为空") @PathVariable String roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        roomService.closeRoom(Long.valueOf(roomId), currentUserId);
        return R.ok("解散房间成功");
    }

    // ==========================================================
    // =                   玩家子资源 (Players)                    =
    // ==========================================================

    @Operation(summary = "加入一个游戏房间", description = "在指定房间的玩家列表中，创建一条代表当前用户的记录。")
    @SaCheckLogin
    @PutMapping("/{roomId}/players")
    public R<JoinRoomResponse> joinRoom(
            @NotBlank(message = "房间ID不能为空") @PathVariable String roomId,
            @Valid @RequestBody JoinRoomRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong(); // 直接使用 Sa-Token API 获取用户ID

        JoinRoomDTO joinRoomDTO = JoinRoomDTO.builder()
                .userId(currentUserId)
                .characterId(Long.valueOf(request.getCharacterId()))
                .roomId(Long.valueOf(roomId))
                .password(request.getPassword())
                .build();

        WebSocketTicketDTO ticketDTO = roomService.requestJoinAndGetTicket(joinRoomDTO);
        JoinRoomResponse response = toApiConverter.toJoinRoomResponse(ticketDTO);

        return R.ok("加入房间成功", response);
    }

    @Operation(summary = "主动退出房间", description = "从指定房间的玩家列表中，删除代表当前用户的记录。")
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
