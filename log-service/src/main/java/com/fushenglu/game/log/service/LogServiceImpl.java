package com.fushenglu.game.log.service;

import com.fushenglu.game.common.core.dto.OperationLogDTO;
import com.fushenglu.game.log.api.LogService;
import com.fushenglu.game.log.manager.entity.Log;
import com.fushenglu.game.log.manager.persistence.LogPersistence;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author MaxHang
 */
@Service
@Slf4j
public class LogServiceImpl implements LogService {
    private final LogPersistence logPersistence;

    @Autowired
    public LogServiceImpl(LogPersistence logPersistence) {
        this.logPersistence = logPersistence;
    }

    @Override
    public void saveLog(OperationLogDTO logMessage) {
        try {
            // 调用私有方法进行DTO到Entity的转换
            Log logEntity = convertDtoToEntity(logMessage);
            // 调用Mapper执行数据库插入操作
            logPersistence.save(logEntity);
        } catch (Exception e) {
            log.error("持久化日志到数据库时发生错误", e);
            // 这里的异常通常不需要向上抛出，因为日志记录失败不应影响主业务。
        }
    }

    /**
     * DTO到Entity的转换器方法。
     * 将所有转换逻辑封装在此，保持主业务方法的清晰。
     *
     * @param dto 日志数据传输对象
     * @return Log 数据库实体
     */
    private Log convertDtoToEntity(OperationLogDTO dto) {
        Log log = new Log();

        // 逐个字段进行映射
        log.setLogUri(dto.getUri());
        log.setLogDescription(dto.getDescription());
        log.setLogOperator(dto.getOperatorType());
        log.setLogRequestMethod(dto.getRequestMethod());
        log.setLogMethod(dto.getClassMethod());
        log.setLogUserId(dto.getUserId());
        log.setLogIp(dto.getIp());
        log.setLogLocation(dto.getLocation());
        log.setLogParam(dto.getParams());
        log.setLogResult(dto.getResult());

        // 如果是异常，将异常信息存入json字段，否则存入正常结果
        String jsonContent = dto.getResult() == 1 ? dto.getExceptionInfo() : dto.getJsonResult();
        log.setLogJson(jsonContent);

        log.setLogTime(dto.getExecutionTime());

        // createdAt, updatedAt, isDeleted 等字段通常由MyBatis Plus的自动填充功能处理，此处无需手动设置。
        return log;
    }
}
