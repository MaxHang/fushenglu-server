package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Schema(description = "开始游戏请求实体")

public class StartGameRequest {

    @Schema(description = "要执行的动作", example = "start", allowableValues = {"start"})
    @NotBlank(message = "动作类型不能为空")
    @Pattern(regexp = "^start$", message = "动作类型必须为 'start'") // 严格限制值必须是 "start"
    private String action;
}
