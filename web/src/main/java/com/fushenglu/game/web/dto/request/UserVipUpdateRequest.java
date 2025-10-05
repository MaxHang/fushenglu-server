package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户VIP等级更新请求
 * @author MaxHang
 */
@Data
@Schema(description = "用户VIP等级更新请求参数")
public class UserVipUpdateRequest {

    @Schema(description = "用户ID", example = "12345")
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID不能为负数")
    private Long userId;

    @Schema(description = "VIP等级", example = "3")
    @NotNull(message = "VIP等级不能为空")
    @Min(value = 1, message = "VIP等级不能为负数")
    private Integer vipLevel;
}
