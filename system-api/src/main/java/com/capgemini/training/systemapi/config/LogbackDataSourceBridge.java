package com.capgemini.training.systemapi.config;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.sql.DataSource;

/**
 * Spring bridge that injects the DataSource into the Logback DatabaseLogAppender
 * after the Spring ApplicationContext has fully started.
 *
 * Day 19 — Connects Spring datasource to Logback appender.
 * Runs after all beans are initialized (ApplicationRunner = post-startup).
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class LogbackDataSourceBridge {

    private final DataSource dataSource;

    @Bean
    public ApplicationRunner injectDataSourceIntoLogback() {
        return args -> {
            DatabaseLogAppender.setDataSource(dataSource);
            log.info("DatabaseLogAppender connected to datasource — DB logging active");
        };
    }
}
