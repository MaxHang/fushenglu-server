package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.validator.annotation.EnumValue;
import com.fushenglu.game.useraccount.api.enums.UserGenderEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户信息更新请求
 * @author MaxHang
 */
@Data
@Schema(description = "用户信息更新请求参数")
public class UserUpdateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -8568992944471181847L;

    @Schema(description = "用户昵称", example = "新昵称")
    private String nickname;

    @Schema(description = "头像URL", example = "https://example.com/avatars/new_avatar.jpg")
    private String avatarUrl;

    @Schema(description = "用户签名", example = "新的个性签名")
    private String signature;

    @Schema(description = "性别 0-未知 1-男 2-女", example = "2", allowableValues = {"0", "1", "2"})
    @Nullable   // 这里只是标明性别可以为空，实际验证EnumValue时，空返回的是true.
    @EnumValue(enumClass = UserGenderEnums.class, message = "性别值必须合法")
    private Integer gender;
}
