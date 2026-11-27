package com.homeenergy.usage_service.dto;

import lombok.Builder;

@Builder
public record UserDto(
    Long id,
    String firstName,
    String lastName,
    String email,
    String address,
    boolean alert,
    double alertThreshold
) {

}
