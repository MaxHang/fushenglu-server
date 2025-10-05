package com.fushenglu.game.log.service.listener;

import com.fushenglu.game.common.core.event.OperationLogEvent;
import com.fushenglu.game.log.api.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 日志事件监听器 (事件消费者)
 *
 * <p>
 * 职责:
 * 1. 监听 Spring 应用上下文中发布的 {@link OperationLogEvent} 事件。
 * 2. 调用 {@link LogService} 来处理接收到的日志数据。
 * </p>
 *
 * <p>
 * 通过异步处理，确保日志的持久化操作不会阻塞触发事件的主业务线程。
 * </p>
 * @author MaxHang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogEventListener {

    /**
     * 注入日志持久化服务。
     */
    private final LogService logService;

    /**
     * 处理操作日志事件的方法。
     *
     * @param event 应用程序发布的日志事件实例。
     */
    // 关键：@EventListener 注解让此方法成为一个事件监听器，
    // Spring会自动将类型匹配的事件（OperationLogEvent）路由到这里。
    @EventListener
    @Async
    // 关键：@Async 注解使得此方法在独立的线程池中执行。
    // 这意味着发布事件的线程（通常是处理HTTP请求的Tomcat线程）会立即返回，
    // 极大地提升了API的响应性能。
    public void onOperationLogEvent(OperationLogEvent event) {
        log.debug("接收到异步日志事件，准备持久化...");
        // 从事件中获取 DTO 数据
        // 调用LogService完成后续的数据库写入操作
        logService.saveLog(event.getLogDTO());
    }
}
