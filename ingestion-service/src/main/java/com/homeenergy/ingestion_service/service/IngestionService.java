package com.homeenergy.ingestion_service.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.homeenergy.kafka.event.EnergyUsageEvent;
import com.homeenergy.ingestion_service.dto.EnergyUsageDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IngestionService {

    private final KafkaTemplate<String, EnergyUsageEvent> kafkaTemplate;

    public IngestionService(KafkaTemplate<String, EnergyUsageEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void ingestEnergyUsage(EnergyUsageDto energyUsageDto) {
        EnergyUsageEvent event = EnergyUsageEvent.builder()
            .deviceId(energyUsageDto.deviceId())
            .energyConsumed(energyUsageDto.energyConsumed())
            .timestamp(energyUsageDto.timestamp())
            .build();

        kafkaTemplate.send("energy-usage", event);
        log.info("Ingested energy usage event: {}", event);
    }
}
