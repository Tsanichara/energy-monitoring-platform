package com.homeenergy.ingestion_service.simulation;
import org.springframework.stereotype.Component;

import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;

import com.homeenergy.ingestion_service.dto.EnergyUsageDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ContinuousDataSimulator implements CommandLineRunner{

    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;
    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    @Override
    public void run(String... args) throws Exception {
        log.info("Continuous data simulation started");
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData(){
        for (int i = 0; i < requestsPerInterval; i++) {
            EnergyUsageDto energyUsage = EnergyUsageDto.builder()
                .deviceId(random.nextLong(1, 6))
                .energyConsumed(Math.round(random.nextDouble(0.0, 2.0) * 100.0) / 100.0)
                .timestamp(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant())
                .build();

            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<EnergyUsageDto> request = new HttpEntity<>(energyUsage, headers);
                restTemplate.postForEntity(ingestionEndpoint, request, Void.class);
                log.info("Mock data sent: {}", energyUsage);
            } catch (Exception e) {
                log.error("Failed to send mock data", e);
            }
        }

    }

}
