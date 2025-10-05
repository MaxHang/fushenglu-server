package com.fushenglu.game.system.common.core.config;

import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executors;

/**
 * 异步配置执行器配置, 启用虚拟线程
 * @author MaxHang
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    /**
     * 自定义异步任务执行器。
     * 这个 Bean 的名称 `applicationTaskExecutor` 是 Spring Boot 的默认约定，
     * 定义它会覆盖掉默认的线程池执行器。
     *
     * @return 使用虚拟线程的 AsyncTaskExecutor
     */
    @Bean(TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME)
    public AsyncTaskExecutor applicationTaskExecutor() {
        // 使用 JDK 21 的新 API 创建一个为每个任务都启动一个新虚拟线程的 Executor
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }
}
