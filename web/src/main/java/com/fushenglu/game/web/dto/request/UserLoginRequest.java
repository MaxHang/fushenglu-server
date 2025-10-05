package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户登录请求
 * @author MaxHang
 */
@Data
@Schema(description = "用户登录请求参数")
public class UserLoginRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 985514952643235569L;

    @Schema(description = "用户名", example = "testuser")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "password123")
    @NotBlank(message = "密码不能为空")
    @Length(min = Constants.USER_PASSWORD_MIN_LENGTH, max = Constants.USER_PASSWORD_MAX_LENGTH, message = "请输入8-16位的密码")
    private String password;
}
