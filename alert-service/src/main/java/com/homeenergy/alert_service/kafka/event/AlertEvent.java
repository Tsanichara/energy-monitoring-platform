package com.homeenergy.alert_service.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {
    private Long userId;
    private String message;
    private Double threshold;
    private Double energyConsumed;
    private String email;

}