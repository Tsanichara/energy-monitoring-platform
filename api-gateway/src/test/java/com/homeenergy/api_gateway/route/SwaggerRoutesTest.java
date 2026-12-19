package com.homeenergy.api_gateway.route;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

class SwaggerRoutesTest {

    @Test
    void routesEachServiceDocumentationToItsOwnRoute() {
        Map<String, RouterFunction<ServerResponse>> routes = Map.of(
                "device", new DeviceServiceRoutes().deviceSwaggerRoute(),
                "ingestion", new IngestionServiceRoutes().ingestionSwaggerRoute(),
                "usage", new UsageServiceRoutes().usageSwaggerRoute(),
                "insight", new InsightServiceRoutes().insightSwaggerRoute());

        routes.forEach((service, route) -> {
            assertTrue(route.route(request("/docs/" + service + "-service/v3/api-docs")).isPresent());
            assertFalse(route.route(request("/docs/user-service/v3/api-docs")).isPresent());
        });
    }

    private ServerRequest request(String path) {
        return ServerRequest.create(new MockHttpServletRequest("GET", path), List.of());
    }
}
