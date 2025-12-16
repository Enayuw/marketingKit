package com.marketingkit.linkgo.admin.config;

import com.marketingkit.linkgo.infrastructure.util.DistributedIdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;

/**
 * packageName com.marketingkit.linkgo.admin.config
 *
 * @author allen.lee
 * @className SnowConfig
 * @date 2025/4/19
 * @description TODO
 */
@Component
@Slf4j
public class SnowConfig {

    @Resource
    private DistributedIdGenerator distributedIdGenerator;

    @PostConstruct
    public void init() {
        distributedIdGenerator.initRegister();
        log.info("Distributed ID generator resources loaded successfully");
    }


    @PreDestroy
    public void destroy() {
        distributedIdGenerator.destroyShutdown();
        log.info("Distributed ID generator resources released successfully");
    }
}
