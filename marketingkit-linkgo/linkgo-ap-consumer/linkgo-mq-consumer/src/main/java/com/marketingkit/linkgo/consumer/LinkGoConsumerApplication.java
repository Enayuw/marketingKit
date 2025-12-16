package com.marketingkit.linkgo.consumer;


import com.marketingkit.linkgo.domain.service.mq.IConsumerService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.metrics.jdbc.DataSourcePoolMetricsAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import tech.dyna.cloud.boot.EnablePrometheusEndpoint;
import tech.dyna.cloud.datasource.EnableDataSourcePrometheus;
import tech.dyna.cloud.jvm.EnablePrometheusJvm;
import tech.dyna.cloud.web.EnablePrometheusTiming;

/**
 * LinkGo consumer application startup class
 */
@SpringBootApplication(exclude = DataSourcePoolMetricsAutoConfiguration.class)
@ComponentScan(basePackages = {"com.marketingkit.linkgo"})
@MapperScan("com.marketingkit.linkgo.infrastructure.db.mapper")
@EnablePrometheusEndpoint
@EnablePrometheusJvm
@EnablePrometheusTiming
@EnableDataSourcePrometheus
@Slf4j
public class LinkGoConsumerApplication {

    private static ConfigurableApplicationContext context;

    public static void main(String[] args) {
        Long start = System.currentTimeMillis();
        log.warn("[linkgo-mq-consumer] Starting up!");
        context = SpringApplication.run(LinkGoConsumerApplication.class, args);
        log.warn("[linkgo-mq-consumer] Startup completed, took {}s", (System.currentTimeMillis() - start) / 1000);
    }
}


