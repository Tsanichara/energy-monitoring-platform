package com.homeenergy.ingestion_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ingestionServiceApiDocs() {
        return new OpenAPI().info(new Info()
                .title("Ingestion Service API")
                .description("API documentation for the Home Energy Tracker ingestion service")
                .version("1.0.0"));
    }

}
