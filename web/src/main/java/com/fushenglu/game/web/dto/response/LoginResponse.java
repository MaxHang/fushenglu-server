package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Data
@Schema(description = "登录响应参数")
public class LoginResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 8121816110849361037L;

    @Schema(description = "token 名称", example = "Authorization")
    public String tokenName;

    @Schema(description = "token 值", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    public String tokenValue;

    @Schema(description = "此 token 是否已经登录", example = "true")
    public Boolean isLogin;

    @Schema(description = "此 token 对应的 LoginId，未登录时为 null", example = "123456")
    public String loginId;

    @Schema(description = "多账号体系下的账号类型", example = "USER")
    public String loginType;

    @Schema(description = "token 剩余有效期（单位: 秒）", example = "86400")
    public long tokenTimeout;

    @Schema(description = "Account-Session 剩余有效时间（单位: 秒）", example = "1800")
    public long sessionTimeout;

    @Schema(description = "Token-Session 剩余有效时间（单位: 秒）", example = "86400")
    public long tokenSessionTimeout;

    @Schema(description = "token 距离被冻结还剩多少时间（单位: 秒）", example = "3600")
    public long tokenActiveTimeout;

    @Schema(description = "登录设备类型", example = "MOBILE_PHONE")
    public String loginDeviceType;

    @Schema(description = "自定义数据（暂无意义，留作扩展）", example = "vip_user")
    public String tag;
}
