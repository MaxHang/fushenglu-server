package com.fushenglu.game.web.dto.request;

import com.fushenglu.game.system.common.core.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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

    @Schema(description = "房间密码（如果房间有密码则必填）", example = "123456")
    @NotBlank(message = "房间密码不能为空")
    @Length(min = Constants.ROOM_CODE_LENGTH, max = Constants.ROOM_CODE_LENGTH, message = "房间密码必须满足字符数量约束")
    private String password;

    @Schema(description = "使用的角色id")
    @NotBlank(message = "角色ID不能为空")
    private String characterId;
}
