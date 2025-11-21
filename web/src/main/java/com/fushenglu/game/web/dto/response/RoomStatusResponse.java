package com.fushenglu.game.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */

@Schema(description = "房间有效性响应参数")
@Data
@Builder
public class RoomStatusResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 3499475157569297002L;

    @Schema(description = "房间是否有效，1表示有效，0表示无效", example = "1")
    private Integer valid;

    @Schema(description = "房间ID，房间有效时生效", example = "1234567890")
    private String id;
}
