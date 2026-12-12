package com.homeenergy.ingestion_service.simulation;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.homeenergy.ingestion_service.dto.EnergyUsageDto;

import jakarta.annotation.PreDestroy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ParallelDataSimulator implements CommandLineRunner{

    private final ExecutorService executorService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${simulation.parallel-threads}")
    private int parallelThreads;
    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;
    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    public ParallelDataSimulator() {
        this.executorService = Executors.newCachedThreadPool();
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("ParallelDataSimulator started with executor service: {}", executorService);
        ((ThreadPoolExecutor) executorService).setCorePoolSize(parallelThreads);

    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        int batchSize = requestsPerInterval / parallelThreads;
        int remainder = requestsPerInterval % parallelThreads;
        for (int i = 0; i < parallelThreads; i++) {
            int requestsForThread = batchSize + (i < remainder ? 1 : 0);
            executorService.submit(() -> {
                for (int j = 0; j < requestsForThread; j++) {
                EnergyUsageDto energyUsage = EnergyUsageDto.builder()
                .deviceId(random.nextLong(1, 20))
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

            });
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        log.info("ParallelDataSimulator shutting down executor service");
    }
}
