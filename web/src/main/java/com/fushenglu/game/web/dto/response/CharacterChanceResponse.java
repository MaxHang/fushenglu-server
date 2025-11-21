package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色机缘响应
 * @author MaxHang
 */
@Data
@Schema(description = "角色机缘响应")
public class CharacterChanceResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 5927506552346219111L;

    @Schema(description = "关系ID", example = "3001")
    private String id;

    @Schema(description = "机缘定义ID", example = "201")
    private Long chanceId;

    @Schema(description = "机缘名称", example = "仙缘")
    private String chanceName;

    @Schema(description = "获得时间")
    private Date createdAt;
}

