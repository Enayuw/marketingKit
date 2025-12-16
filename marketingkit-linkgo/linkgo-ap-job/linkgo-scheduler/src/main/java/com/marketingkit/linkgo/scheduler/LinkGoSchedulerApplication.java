package com.marketingkit.linkgo.scheduler;


import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.metrics.jdbc.DataSourcePoolMetricsAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import tech.dyna.cloud.boot.EnablePrometheusEndpoint;
import tech.dyna.cloud.datasource.EnableDataSourcePrometheus;
import tech.dyna.cloud.jvm.EnablePrometheusJvm;
import tech.dyna.cloud.web.EnablePrometheusTiming;

/**
 * LinkGo scheduler service startup class
 */
@SpringBootApplication(exclude = DataSourcePoolMetricsAutoConfiguration.class)
@ComponentScan(basePackages = {"com.marketingkit.linkgo"})
@MapperScan("com.marketingkit.linkgo.infrastructure.db.mapper")
@ImportResource(locations = {"classpath:scheduler.xml"})
@EnablePrometheusEndpoint
@EnablePrometheusJvm
@EnablePrometheusTiming
@EnableDataSourcePrometheus
@Slf4j
public class LinkGoSchedulerApplication {
    public static void main(String[] args) {
        Long start = System.currentTimeMillis();
        log.warn("[linkgo-scheduler] Starting up!");
        SpringApplication.run(LinkGoSchedulerApplication.class, args);
        log.warn("[linkgo-scheduler] Startup completed, took {}s", (System.currentTimeMillis() - start) / 1000);
    }
}