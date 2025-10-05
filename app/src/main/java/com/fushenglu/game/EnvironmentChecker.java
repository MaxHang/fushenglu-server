package com.fushenglu.game;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * @author MaxHang
 */
@Component
@Slf4j
public class EnvironmentChecker implements ApplicationRunner {
    @Autowired
    private Environment environment;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.debug("========================================================================");
        log.debug("--- CHECKING SPRING BOOT DATABASE CONFIGURATION ---");
        log.debug(">>> spring.datasource.url      = {}", environment.getProperty("spring.datasource.url"));
        log.debug(">>> spring.datasource.username = {}", environment.getProperty("spring.datasource.username"));
        log.debug(">>> spring.datasource.password = {}", environment.getProperty("spring.datasource.password"));
        log.debug("========================================================================\n\n");
    }
}
