package com.homeenergy.device_service.service;

import com.homeenergy.device_service.dto.DeviceDto;

import org.springframework.stereotype.Service;
import com.homeenergy.device_service.repository.DeviceRepository;
import com.homeenergy.device_service.entity.Device;

@Service
public class DeviceService {

    private DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public DeviceDto getDeviceById(Long id) {
        Device device = deviceRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Device not found"));
        return mapToDto(device);
    }

    private DeviceDto mapToDto(Device device) {
        return DeviceDto.builder()
                .id(device.getId())
                .name(device.getName())
                .type(device.getType())
                .location(device.getLocation())
                .userId(device.getUserId())
                .build();
    }
}
