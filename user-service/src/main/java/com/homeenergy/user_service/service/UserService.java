package com.homeenergy.user_service.service;

import org.springframework.stereotype.Service;

import com.homeenergy.user_service.dto.UserDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class UserService {
    

    public UserDto createUser(UserDto userDto) {
        log.info("Creating user: {}", userDto);
        // Implement the logic to create a user
        return userDto;
    }
}
