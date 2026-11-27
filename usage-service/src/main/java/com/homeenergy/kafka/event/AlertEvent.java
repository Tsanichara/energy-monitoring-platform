package com.homeenergy.kafka.event;

import lombok.Builder;

@Builder
public record AlertEvent(
        Long userId,
        String message,
        Double threshold,
        Double energyConsumed,
        String email
) {

}
