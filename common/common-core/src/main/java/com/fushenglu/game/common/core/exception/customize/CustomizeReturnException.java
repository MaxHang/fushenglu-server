package com.fushenglu.game.common.core.exception.customize;

import com.fushenglu.game.common.core.base.ReturnCode;
import com.fushenglu.game.common.core.exception.CustomizeException;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.io.Serial;

/**
 * @author MaxHang
 * @date 2025/9/20 19:59
 * @description: ...
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomizeReturnException extends CustomizeException {

    @Serial
    private static final long serialVersionUID = -4532624023533984977L;

    public CustomizeReturnException() {
        this.returnCode = ReturnCode.FAIL;
        this.msg = ReturnCode.FAIL.getMsg();
    }

    public CustomizeReturnException(ReturnCode returnCode) {
        this.returnCode = returnCode;
        this.msg = returnCode.getMsg();
    }

    public CustomizeReturnException(ReturnCode returnCode, String msg) {
        this.returnCode = returnCode;
        this.msg = StringUtils.isBlank(msg) ? returnCode.getMsg() : msg;
    }

    public CustomizeReturnException(ReturnCode returnCode, String msg, Throwable cause) {
        this.returnCode = returnCode;
        this.msg = StringUtils.isBlank(msg) ? returnCode.getMsg() : msg;
    }

    @Override
    public String getMessage() {
        return this.msg;
    }
}
