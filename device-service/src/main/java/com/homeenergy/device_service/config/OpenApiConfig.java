package com.homeenergy.device_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI deviceServiceApiDocs() {
        return new OpenAPI().info(new Info()
                .title("Device Service API")
                .description("API documentation for the Home Energy Tracker device service")
                .version("1.0.0"));
    }

}
