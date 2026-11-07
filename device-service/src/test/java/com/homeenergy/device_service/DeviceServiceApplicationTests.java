package com.homeenergy.device_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.homeenergy.device_service.entity.Device;
import com.homeenergy.device_service.model.DeviceType;
import com.homeenergy.device_service.repository.DeviceRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@SpringBootTest
class DeviceServiceApplicationTests {

	public static final int DEVICE_COUNT = 30;
	public static final int USER_COUNT = 10;

	@Autowired
	private DeviceRepository deviceRepository;

	@Test
	void contextLoads() {
	}

	@Disabled
	@Test
	void createDevices() {
		for (int i = 0; i < DEVICE_COUNT; i++) {
			var device = Device.builder()
				.name("Device " + i)
				.type(DeviceType.values()[i % DeviceType.values().length])
				.location("Location" + ((i % 3) + 1))
				.userId((long) ((i % USER_COUNT ) + 1))
				.build();

			deviceRepository.save(device);
		}
		log.info("Created {} devices", DEVICE_COUNT);
	}

}
