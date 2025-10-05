package com.fushenglu.game.common.core.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 基于Hutool雪花算法的分布式ID生成器 (作为Spring Bean)。
 * <p>
 * 通过将 Snowflake 实例注册为 Spring 的单例 Bean，我们可以在整个应用中
 * 方便地注入并使用它，同时将 workerId 和 datacenterId 的配置外部化，
 * 从 application.yml 或环境变量中读取。
 * </p>
 * <p>
 * 这确保了每个部署的应用实例都可以被分配一个唯一的 workerId 和 datacenterId，
 * 从而避免了ID碰撞的风险。
 * </p>
 */
@Component
public class SnowflakeIdGenerator {

    private final Snowflake snowflake;

    /**
     * 构造函数注入配置。
     * Spring Boot 启动时，会自动从配置文件中读取 app.snowflake.worker-id 和
     * app.snowflake.datacenter-id 的值，并注入到这里。
     *
     * @param workerId      工作机器ID (0-31)
     * @param datacenterId  数据中心ID (0-31)
     */
    public SnowflakeIdGenerator(
            @Value("${app.snowflake.worker-id}") long workerId,
            @Value("${app.snowflake.datacenter-id}") long datacenterId
    ) {
        this.snowflake = IdUtil.getSnowflake(workerId, datacenterId);
    }

    /**
     * 生成下一个分布式唯一ID。
     * 此方法是线程安全的。
     *
     * @return 生成的Long类型ID
     */
    public Long nextId() {
        return this.snowflake.nextId();
    }

    // 如果您需要，也可以将之前的加解密方法（如 AES128Util）作为这个 Bean 的一部分，
    // 或者将它们封装在另一个独立的 Bean 中。
}