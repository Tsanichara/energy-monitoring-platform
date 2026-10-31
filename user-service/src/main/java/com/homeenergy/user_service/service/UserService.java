package com.homeenergy.user_service.service;

import org.springframework.stereotype.Service;
import com.homeenergy.user_service.repository.UserRepository;
import com.homeenergy.user_service.dto.UserDto;
import com.homeenergy.user_service.entity.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto createUser(UserDto userDto) {
        log.info("Creating user: {}", userDto);
        
        final User createdUser = User.builder()
                .firstName(userDto.getFirstName())
                .lastName(userDto.getLastName())
                .email(userDto.getEmail())
                .address(userDto.getAddress())
                .alert(userDto.isAlert())
                .alertThreshold(userDto.getAlertThreshold())
                .build();
        User saved =userRepository.save(createdUser);

        return toDto(saved);
    }

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .address(user.getAddress())
                .alert(user.isAlert())
                .alertThreshold(user.getAlertThreshold())
                .build();
    }

    public UserDto getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return null;
        }
        return toDto(user);
    }

    public void updateUser(Long id, UserDto userDto) {
        log.info("Updating user with id: {}", id);
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        existingUser.setFirstName(userDto.getFirstName());
        existingUser.setLastName(userDto.getLastName());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setAddress(userDto.getAddress());
        existingUser.setAlert(userDto.isAlert());
        existingUser.setAlertThreshold(userDto.getAlertThreshold());
        userRepository.save(existingUser);
    }

    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        userRepository.delete(existingUser);
    }
}
