package com.homeenergy.alert_service.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.homeenergy.kafka.event.AlertEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AlertService {

    @KafkaListener(topics = "energy-alerts", groupId = "alert-service")
    public void handleAlertEvent(AlertEvent alertEvent) {
        log.info("Received alert event: {}", alertEvent);

        
    }

}
