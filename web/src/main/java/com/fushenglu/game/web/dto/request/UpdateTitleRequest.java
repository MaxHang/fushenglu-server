package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新角色称号请求
 * @author MaxHang
 */
@Data
@Schema(description = "更新角色称号请求")
public class UpdateTitleRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1234567890123456795L;

    @Schema(description = "称号名称", example = "剑圣")
    @NotBlank(message = "称号名称不能为空")
    @Size(max = 50, message = "称号名称长度不能超过50个字符")
    private String name;
}
