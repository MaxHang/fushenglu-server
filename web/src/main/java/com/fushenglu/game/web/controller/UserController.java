package com.fushenglu.game.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.fushenglu.game.common.core.base.Constants;
import com.fushenglu.game.common.core.enums.OperatorType;
import com.fushenglu.game.common.web.log.annotation.Loggable;
import com.fushenglu.game.useraccount.api.UserService;
import com.fushenglu.game.useraccount.api.vo.UserInfoVO;
import com.fushenglu.game.common.core.base.R;
import com.fushenglu.game.web.converter.ToApiConverter;
import com.fushenglu.game.web.dto.request.*;
import com.fushenglu.game.web.dto.response.LoginResponse;
import com.fushenglu.game.web.dto.response.UserInfoResponse;
import com.fushenglu.game.web.satoken.AuthHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author MaxHang
 */
@RestController
@RequestMapping("/users")
@Tag(name="用户模块", description = "用户相关接口")
public class UserController {
    private final UserService userService;
    private final ToApiConverter userConverter;
    private final AuthHelper authHelper;

    @Autowired
    public UserController(
            UserService userService,
            ToApiConverter userConverter,
            AuthHelper authHelper
    ) {
        this.userConverter = userConverter;
        this.userService = userService;
        this.authHelper = authHelper;
    }

    /**
     * 玩家注册
     */
    @Operation(summary = "玩家注册", description = "玩家注册接口，提供玩家注册功能，幂等实现")
    @PostMapping("")
    @Loggable(description = "玩家注册", operatorType = OperatorType.INSERT)
    public R<Void> registerPlayer(@Valid @RequestBody UserRegisterRequest request) {
        userService.registerPlayer(userConverter.toApiDto(request));
        return R.ok("注册成功");
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户登录接口，提供用户登录功能")
    @PostMapping("/tokens")
    @Loggable(description = "用户登录", operatorType = OperatorType.QUERY)
    public R<LoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        UserInfoVO userInfo = userService.login(userConverter.toApiDto(request));
        authHelper.login(userInfo);
        return R.ok("登录成功", userConverter.toLoginResponse(StpUtil.getTokenInfo()));
    }

    /**
     * 获取用户信息
     */
    @Operation(summary = "获取用户信息", description = "根据登录token获取用户的基本信息")
    @SaCheckLogin
    @GetMapping("/me")
    @Loggable(description = "获取用户信息", operatorType = OperatorType.QUERY)
    public R<UserInfoResponse> getUserInfo() {
        UserInfoVO userInfo = userService.info(StpUtil.getLoginIdAsLong());
        UserInfoResponse response = userConverter.toInfoResponse(userInfo);
        return R.ok(response);
    }

    /**
     * 更新用户基本信息
     */
    @Operation(summary = "更新用户基本信息", description = "更新用户的基本信息，如昵称、头像、个性签名等")
    @SaCheckLogin
    @PutMapping("/me")
    @Loggable(description = "更新用户基本信息", operatorType = OperatorType.UPDATE)
    public R<Void> updateUser(@Valid @RequestBody UserUpdateRequest request) {
        userService.update(userConverter.toApiDto(request, StpUtil.getLoginIdAsLong()));
        return R.ok("更新成功");
    }

    /**
     * 更新用户手机号
     */
    @Operation(summary = "更新用户手机号", description = "更新用户的手机号信息")
    @SaCheckLogin
    @PatchMapping("/me/phone")
    @Loggable(description = "用户更新用户手机号", operatorType = OperatorType.UPDATE)
    public R<Void> updatePhone(@Valid @RequestBody UserPhoneUpdateRequest request) {
        userService.updatePhone(userConverter.toApiDto(request, StpUtil.getLoginIdAsLong()));
        return R.ok("手机号更新成功");
    }

    /**
     * 更新用户VIP等级
     */
    @Operation(summary = "更新用户VIP等级", description = "更新用户的VIP等级信息")
    @SaCheckRole(Constants.ROLE_ADMIN)
    @PatchMapping("/me/vip")
    @Loggable(description = "更新用户VIP等级", operatorType = OperatorType.UPDATE)
    public R<Void> updateVipLevel(@Valid @RequestBody UserVipUpdateRequest request) {
        userService.updateVipLevel(userConverter.toApiDto(request));
        return R.ok("VIP等级更新成功");
    }



    /**
     * GM注册
     */
    @Operation(summary = "GM注册", description = "gm注册接口，提供gm注册功能，幂等实现")
    @SaCheckRole(Constants.ROLE_ADMIN)
    @PostMapping("/gms")
    @Loggable(description = "管理员添加gm", operatorType = OperatorType.INSERT)
    public R<Void> addGM(@Valid @RequestBody UserRegisterRequest request) {
        userService.registerGm(userConverter.toApiDto(request));
        return R.ok("注册成功");
    }
}
