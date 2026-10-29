package com.homeenergy.user_service.dto;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder
public class UserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String address;
    private boolean alert;
    private double alertThreshold;
}
