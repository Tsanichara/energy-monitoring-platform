package com.homeenergy.api_gateway.route;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class UsageServiceRoutes {

    @Bean
    public RouterFunction<ServerResponse> usageSwaggerRoute() {
        return route("usage-service-api-docs")
                .route(RequestPredicates.path("/docs/usage-service/v3/api-docs"), http())
                .before(uri("http://localhost:8083"))
                .filter(setPath("/v3/api-docs"))
                .build();
    }
}
