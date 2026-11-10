package com.homeenergy.ingestion_service.service;

import org.springframework.stereotype.Service;
import com.homeenergy.ingestion_service.dto.EnergyUsageDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IngestionService {

    public void ingestEnergyUsage(EnergyUsageDto energyUsageDto) {
        log.info("Ingesting energy usage: {}", energyUsageDto);
    }
}
