package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * @author MaxHang
 */
@Data
@Schema(description = "角色删除响应参数")
@Builder
public class CharacterIdResponse {

    @Schema(description = "被删除的角色ID", example = "10001")
    private String characterId;
}
