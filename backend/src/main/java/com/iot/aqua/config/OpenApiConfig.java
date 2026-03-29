package com.iot.aqua.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
            .title("智慧水产养殖监控与联动平台 API")
            .version("v0.1.0")
            .description("平台后端接口文档，供后台、大屏与联调统一使用。"));
    }
}
