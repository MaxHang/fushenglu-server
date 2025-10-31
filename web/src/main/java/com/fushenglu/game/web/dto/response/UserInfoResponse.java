package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户信息响应
 * @author MaxHang
 */
@Data
@Schema(description = "用户信息响应参数")
public class UserInfoResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 8683462942928010842L;

    @Schema(description = "用户ID", example = "10001")
    private String id;

    @Schema(description = "用户名", example = "xyh001")
    private String username;

    @Schema(description = "用户昵称", example = "游戏达人")
    private String nickname;

    @Schema(description = "头像URL", example = "https://example.com/avatars/user10001.jpg")
    private String avatarUrl;

    @Schema(description = "用户签名", example = "人生如戏，全靠演技")
    private String signature;

    @Schema(description = "手机号码", example = "13800138000")
    private String phoneNumber;

    @Schema(description = "性别 1-未知 2-男 3-女", example = "1", allowableValues = {"1", "2", "3"})
    private Integer gender;

    @Schema(description = "VIP等级", example = "3")
    private Integer vipLevel;

    @Schema(description = "用户角色 1-普通用户 2-gm 3-管理员", example = "1", allowableValues = {"1", "2", "3"})
    private Integer role;
}
