package com.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("学籍管理系统 API 文档")
                        .description("基于 SpringBoot 3 的学籍管理系统后端接口文档")
                        .version("v0.0.1"));
    }
}
