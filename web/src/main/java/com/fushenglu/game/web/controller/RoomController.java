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
import com.fushenglu.game.web.dto.response.RoomInfoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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


    @Operation(summary = "创建新房间", description = "用户创建一个新的游戏房间，并自动成为房主。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @PostMapping("")
    public R<RoomInfoResponse> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        // 步骤 1: 从安全上下文中获取当前用户ID
        Long currentUserId = StpUtil.getLoginIdAsLong();
        // 在实际应用中，如果 userIdResolver 返回 null，通常会被一个安全拦截器提前拦截并返回 401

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

    @Operation(summary = "开始游戏", description = "由房主调用，用于锁定房间、分配角色并正式开始游戏。")
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @PostMapping("/{roomId}/start")
    public R<Void> startGame(@PathVariable Long roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();

        roomService.startGame(roomId, currentUserId);
        return R.ok("开始游戏!");
    }

    @Operation(summary = "加入房间", description = "加入游戏房间")
    @SaCheckLogin
    @PutMapping("/{roomId}/join")
    public R<String> joinRoom(
            @PathVariable Long roomId,
            @RequestBody JoinRoomRequest request) {

        Long currentUserId = StpUtil.getLoginIdAsLong(); // 直接使用 Sa-Token API 获取用户ID

        JoinRoomDTO joinRoomDTO = JoinRoomDTO.builder()
                .userId(currentUserId)
                .characterId(request.getCharacterId())
                .roomId(roomId)
                .password(request.getPassword())
                .build();

        WebSocketTicketDTO ticketDTO = roomService.requestJoinAndGetTicket(joinRoomDTO);

        return R.ok("加入房间成功", ticketDTO.getTicket());
    }

    @Operation(summary = "主动退出房间", description = "用户主动点击退出房间按钮。后端将根据游戏状态执行相应逻辑。")
    @SaCheckLogin
    @DeleteMapping("/{roomId}/leave")
    public R<Void> leaveRoom(@PathVariable Long roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();

        // 调用统一的业务方法
        roomService.leaveRoom(roomId, currentUserId);

        // 成功后，客户端应主动关闭 WebSocket 连接
        return R.ok("退出房间成功");
    }

    @Operation(summary = "关闭/解散房间", description = "由房主调用，关闭当前房间并踢出所有玩家。")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "房间关闭成功"),
//            @ApiResponse(responseCode = "403", description = "无权限操作"),
//            @ApiResponse(responseCode = "404", description = "房间不存在")
//    })
    @SaCheckRole(value = {Constants.ROLE_GM, Constants.ROLE_ADMIN}, mode = SaMode.OR)
    @DeleteMapping("/{roomId}")
    public R<Void> closeRoom(@PathVariable Long roomId) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        roomService.closeRoom(roomId, currentUserId);
        return R.ok("解散房间成功");
    }

    @Operation(summary = "获取公共房间列表", description = "获取所有处于“准备中”状态的房间，用于大厅展示。")
//    @ApiResponse(responseCode = "200", description = "成功获取列表")
    @SaCheckLogin
    @GetMapping("")
    public R<List<RoomInfoResponse>> getPublicRooms() {
        // 这个接口通常不需要登录，但我们可以加上
        // StpUtil.checkLogin();

        List<RoomInfoVO> roomDTOs = roomService.getPublicRooms();
        List<RoomInfoResponse> response = roomDTOs.stream()
                .map(toApiConverter::toInfoResponse)
                .collect(Collectors.toList());
        return R.ok("获取房间列表成功", response);
    }

    @Operation(summary = "查询指定房间的实时信息", description = "获取房间的详细信息，包括当前的在线玩家数量。")
    @SaCheckLogin
    @GetMapping("/{roomId}")
    public R<RoomInfoResponse> getRoomDetails(@PathVariable Long roomId) {
        // 通常这类查询接口也需要登录才能访问
        RoomInfoVO roomDetails = roomService.getRoomDetails(roomId);
        RoomInfoResponse response = toApiConverter.toInfoResponse(roomDetails);
        return R.ok("获取房间详情成功", response);
    }
}
