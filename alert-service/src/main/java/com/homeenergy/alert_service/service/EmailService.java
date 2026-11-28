package com.homeenergy.alert_service.service;

import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.homeenergy.alert_service.entity.Alert;
import com.homeenergy.alert_service.repository.AlertRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final AlertRepository alertRepository;

    public EmailService(JavaMailSender mailSender, AlertRepository alertRepository) {
        this.mailSender = mailSender;
        this.alertRepository = alertRepository;
    }

    public void sendEmail(String to, String subject, String body, Long userId) {
        log.info("Sending email to: {} with subject: {}", to, subject);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom("noreply@homeenergy.com");
        message.setSubject(subject);
        message.setText(body);

        try{
            mailSender.send(message);

            final Alert alertSent = Alert.builder()
                    .userId(userId)
                    .createdAt(java.time.LocalDateTime.now())
                    .sent(true)
                    .build();
            
            alertRepository.saveAndFlush(alertSent);


        } catch (Exception e) {
            log.error("Failed to send email to userId: {}", userId, e);
            final Alert alertFailed = Alert.builder()
                    .userId(userId)
                    .createdAt(java.time.LocalDateTime.now())
                    .sent(false)
                    .build();
            alertRepository.saveAndFlush(alertFailed);
            return;
        }
        log.info("Email sent successfully to: {}", to);
    }
}
