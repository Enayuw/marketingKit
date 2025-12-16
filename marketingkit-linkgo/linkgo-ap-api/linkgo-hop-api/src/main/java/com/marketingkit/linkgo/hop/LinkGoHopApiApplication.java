package com.marketingkit.linkgo.hop;

import tech.dyna.cloud.boot.EnablePrometheusEndpoint;
import tech.dyna.cloud.datasource.EnableDataSourcePrometheus;
import tech.dyna.cloud.jvm.EnablePrometheusJvm;
import tech.dyna.cloud.web.EnablePrometheusTiming;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.metrics.jdbc.DataSourcePoolMetricsAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = DataSourcePoolMetricsAutoConfiguration.class)
@ComponentScan(basePackages = {"com.marketingkit.linkgo"})
@MapperScan("com.marketingkit.linkgo.infrastructure.db.mapper")
@EnablePrometheusEndpoint
@EnablePrometheusJvm
@EnablePrometheusTiming
@EnableDataSourcePrometheus
@Slf4j
public class LinkGoHopApiApplication {
    public static void main(String[] args) {
        log.warn("[linkgo-hop-api] Starting up!");
        Long start = System.currentTimeMillis();
        SpringApplication.run(LinkGoHopApiApplication.class, args);
        log.warn("[linkgo-hop-api] Startup completed, took {}s", (System.currentTimeMillis() - start) / 1000);
    }
}
