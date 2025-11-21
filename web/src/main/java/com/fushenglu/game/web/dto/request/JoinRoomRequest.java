package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author MaxHang
 */
@Data
@Schema(description = "加入房间请求体")
public class JoinRoomRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 4853862321698845681L;

    @Schema(description = "使用的角色id, GM 应该为 0", example = "1234567890")
    private String characterId;
}
