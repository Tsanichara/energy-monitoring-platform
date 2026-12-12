package com.homeenergy.usage_service.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class DeviceDtoTest {

    @Test
    void deserializesDeviceServiceResponseWithoutEnergyConsumed() {
        String json = """
                {"id":1,"name":"Speakers","type":"SPEAKER","location":"Living Room","userId":2}
                """;

        DeviceDto device = JsonMapper.builder().build().readValue(json, DeviceDto.class);

        assertEquals(1L, device.id());
        assertEquals(2L, device.userId());
        assertNull(device.energyConsumed());
    }

    @Test
    void preservesEnergyConsumedWhenProvided() {
        String json = """
                {"id":1,"name":"Speakers","type":"SPEAKER","location":"Living Room","userId":2,"energyConsumed":1.5}
                """;

        DeviceDto device = JsonMapper.builder().build().readValue(json, DeviceDto.class);

        assertEquals(1.5, device.energyConsumed());
    }
}
