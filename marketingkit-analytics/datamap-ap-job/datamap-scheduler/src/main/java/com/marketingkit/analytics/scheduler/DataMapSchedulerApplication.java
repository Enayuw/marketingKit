package com.marketingkit.analytics.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import tech.dyna.cloud.boot.EnablePrometheusEndpoint;
import tech.dyna.cloud.datasource.EnableDataSourcePrometheus;
import tech.dyna.cloud.jvm.EnablePrometheusJvm;
import tech.dyna.cloud.web.EnablePrometheusTiming;

/**
 * Marketing Analytics Scheduler Application
 * 
 * Scheduled task service for data statistics, analysis and cleanup tasks
 * 
 * @author Austin
 * @since 2025/10/16
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.marketingkit.analytics"})
@MapperScan("com.marketingkit.analytics.infrastructure.db.mapper")
@ImportResource(locations = {"classpath:scheduler.xml"})
@EnablePrometheusEndpoint
@EnablePrometheusJvm
@EnablePrometheusTiming
@EnableDataSourcePrometheus
@Slf4j
public class DataMapSchedulerApplication {
    public static void main(String[] args) {
        Long start = System.currentTimeMillis();
        log.warn("[datamap-scheduler] Starting up!");
        SpringApplication.run(DataMapSchedulerApplication.class, args);
        log.warn("[datamap-scheduler] Startup completed, took {}s", (System.currentTimeMillis() - start) / 1000);
    }
}
