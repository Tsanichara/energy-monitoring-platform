package com.homeenergy.user_service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.homeenergy.user_service.repository.UserRepository;
import com.homeenergy.user_service.entity.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@SpringBootTest
class UserServiceApplicationTests {

	public static final int USER_COUNT = 10;

	@Autowired
	private UserRepository userRepository;

	@Test
	void contextLoads() {
	}

	@Disabled
	@Test
	void addUsersToDB() {
		for (int i = 0; i < USER_COUNT; i++) {
			var user = User.builder()
				.firstName("User " + i)
				.lastName("Last " + i)
				.email("user" + i + "@example.com")
				.address(i + "Sample St")
				.alert(i % 2 == 0)
				.alertThreshold(1000.0 + i)
				.build();

			userRepository.save(user);
		}
		log.info("Created {} users", USER_COUNT);
	}
}
