package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.common.core.base.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户手机号更新请求
 * @author MaxHang
 */
@Data
@Schema(description = "用户更新手机号请求参数")
public class UserPhoneUpdateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 6265275486972768497L;

    @Schema(description = "手机号", example = "13800138000")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = Constants.REGEX_CHINESE_PHONE_STR, message = "手机号格式不正确")
    private String phoneNumber;
}
