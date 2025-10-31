package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户注册请求
 * @author MaxHang
 */
@Data
@Schema(description = "用户注册请求参数")
public class UserRegisterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -5328080254010841847L;

    @Schema(description = "用户名", example = "testuser")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "password123")
    @NotBlank(message = "密码不能为空")
    @Length(min = Constants.USER_PASSWORD_MIN_LENGTH, max = Constants.USER_PASSWORD_MAX_LENGTH, message = "请输入8-16位的密码")
    private String password;

    @Schema(description = "确认密码", example = "password123")
    @NotBlank(message = "确认密码不能为空")
    @Length(min = Constants.USER_PASSWORD_MIN_LENGTH, max = Constants.USER_PASSWORD_MAX_LENGTH, message = "请输入8-16位的密码")
    private String checkPassword;
}
