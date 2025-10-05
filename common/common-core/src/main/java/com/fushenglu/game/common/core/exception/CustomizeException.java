package com.fushenglu.game.common.core.exception;

import com.fushenglu.game.common.core.base.ReturnCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author MaxHang
 * @date 2025/9/20 19:57
 * @description: ...
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomizeException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 5197994463669958398L;

    public ReturnCode returnCode = null;

    public String msg = null;
}
