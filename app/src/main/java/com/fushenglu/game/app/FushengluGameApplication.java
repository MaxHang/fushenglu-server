package com.fushenglu.game.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot 会扫描所有依赖模块中的组件
// basePackages 可以更精确地指定扫描路径，但通常默认即可
@SpringBootApplication(scanBasePackages = "com.fushenglu.game")
public class FushengluGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(FushengluGameApplication.class, args);
    }

}