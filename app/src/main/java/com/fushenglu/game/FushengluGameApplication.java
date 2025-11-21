package com.fushenglu.game;

import com.github.xiaoymin.knife4j.spring.configuration.Knife4jProperties;
import jakarta.annotation.PostConstruct;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.net.URL;

// Spring Boot 会扫描所有依赖模块中的组件
// basePackages 可以更精确地指定扫描路径，但通常默认即可
@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties(Knife4jProperties.class)     // 无法自动注入Knife4jProperties，这里显示注入
@MapperScan("com.fushenglu.game.**.mapper")
public class FushengluGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(FushengluGameApplication.class, args);
    }

    // ↓↓↓↓↓↓ 添加这个内部类 ↓↓↓↓↓↓
    @Component
    public static class ClasspathChecker {
        @PostConstruct
        public void check() {
            System.out.println("\n\n================ CHECKING CLASSPATH ================");
            // 我们尝试加载那个本应存在的自动配置文件
            URL resource = this.getClass().getClassLoader().getResource("META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports");
            if (resource != null) {
                System.out.println("SUCCESS: Found AutoConfiguration.imports at: " + resource);
            } else {
                System.err.println("FAILURE: Could NOT find AutoConfiguration.imports on the classpath!");
            }
            System.out.println("===================================================\n\n");
        }
    }
    // ↑↑↑↑↑↑ 添加这个内部类 ↑↑↑↑↑↑
}