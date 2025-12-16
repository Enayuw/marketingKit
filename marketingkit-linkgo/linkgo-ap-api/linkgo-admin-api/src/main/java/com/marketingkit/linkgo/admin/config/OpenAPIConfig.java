package com.marketingkit.linkgo.admin.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.annotation.Resource;

@Configuration
public class OpenAPIConfig {

    @Resource
    Environment environment;

    @Bean
    public OpenAPI customOpenAPI() {

        String activeProfile = environment.getActiveProfiles()[0];

        OpenAPI info = new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .info(new Info()
                        .title("LinkGo Admin API")
                        .description("LinkGo Short Link Backend Management API Documentation")
                        .version("v1.0.0")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
        if(!"dev".equals(activeProfile)){
            info.addServersItem(new Server().url("/compass-api/api/linkgo-admin-api"));
            info.addServersItem(new Server().url("/api/linkgo-admin-api"));
        }
        return info;
    }
}
