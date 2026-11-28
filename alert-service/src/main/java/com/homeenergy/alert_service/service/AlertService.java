package com.homeenergy.alert_service.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.homeenergy.kafka.event.AlertEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AlertService {

    private final EmailService emailService;

    public AlertService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "energy-alerts", groupId = "alert-service")
    public void handleAlertEvent(AlertEvent alertEvent) {
        log.info("Received alert event: {}", alertEvent);

        //send email alert
        final String subject = "Energy Usage Alert for User " + alertEvent.getUserId();
        final String message = "Alert: " + alertEvent.getMessage() + 
                "\nThreshold: " + alertEvent.getThreshold() +
                "\nEnergy Consumed: " + alertEvent.getEnergyConsumed();
        
        emailService.sendEmail(alertEvent.getEmail(), subject, message, alertEvent.getUserId());

    }

}
