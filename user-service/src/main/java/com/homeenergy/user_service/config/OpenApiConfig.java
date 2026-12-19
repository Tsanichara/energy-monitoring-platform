package com.homeenergy.user_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userServiceApiDocs() {
        return new OpenAPI().info(new Info()
                .title("User Service API")
                .description("API documentation for the Home Energy Tracker user service")
                .version("1.0.0"));
    }

}
