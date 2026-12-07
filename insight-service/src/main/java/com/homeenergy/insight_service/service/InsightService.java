package com.homeenergy.insight_service.service;

import org.springframework.stereotype.Service;

import com.homeenergy.insight_service.client.UsageClient;
import com.homeenergy.insight_service.dto.InsightDto;
import com.homeenergy.insight_service.dto.UsageDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class InsightService {

    private UsageClient usageClient;

    public InsightService(UsageClient usageClient) {
        this.usageClient = usageClient;
    }

    public InsightDto getOverview(Long userId) {
        //Fetch data from Usage Service
        final UsageDto usageData = usageClient.getXDaysUsageForUser(userId, 3);
    }

}
