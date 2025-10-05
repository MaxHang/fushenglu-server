package com.fushenglu.game.log.api;

import com.fushenglu.game.common.core.dto.OperationLogDTO;

/**
 * @author MaxHang
 */
public interface LogService {

    void saveLog(OperationLogDTO logMessage);
}
