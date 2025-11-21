package com.fushenglu.game.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建角色请求参数
 * Note: CharacterMetaData and CharacterDyData are in the same package
 * @author MaxHang
 */
@Schema(description = "创建角色请求参数")
@Data
public class CreateCharacterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -4410868841906329177L;

    @Schema(description = "角色元数据")
    @NotNull(message = "角色元数据不能为空")
    @Valid
    private CharacterMetaData metaData;

    @Schema(description = "角色动态数据")
    @NotNull(message = "角色动态数据不能为空")
    @Valid
    private CharacterDyData dyData;
}

