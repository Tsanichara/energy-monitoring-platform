package com.homeenergy.api_gateway.route;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.function.ServerRequest;

class DeviceServiceRoutesTest {

    @Test
    void routesExistingDeviceEndpoints() {
        var route = new DeviceServiceRoutes().deviceRoute();

        assertTrue(route.route(request("GET", "/api/v1/device/1")).isPresent());
        assertTrue(route.route(request("POST", "/api/v1/device/create")).isPresent());
        assertFalse(route.route(request("GET", "/api/v1/devices/1")).isPresent());
    }

    private ServerRequest request(String method, String path) {
        return ServerRequest.create(new MockHttpServletRequest(method, path), List.of());
    }
}
