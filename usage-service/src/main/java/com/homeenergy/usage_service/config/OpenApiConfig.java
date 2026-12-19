package com.homeenergy.usage_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI usageServiceApiDocs() {
        return new OpenAPI().info(new Info()
                .title("Usage Service API")
                .description("API documentation for the Home Energy Tracker usage service")
                .version("1.0.0"));
    }

}
