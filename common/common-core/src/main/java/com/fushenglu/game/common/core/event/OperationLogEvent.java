package com.fushenglu.game.common.core.event;

import com.fushenglu.game.common.core.dto.OperationLogDTO;
import lombok.Getter;

/**
 * @author MaxHang
 */
@Getter
public class OperationLogEvent {

    private final OperationLogDTO logDTO;

    public OperationLogEvent(OperationLogDTO logDTO) {
        this.logDTO = logDTO;
    }
}
