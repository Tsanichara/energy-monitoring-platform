package com.homeenergy.device_service.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.homeenergy.device_service.entity.Device;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

}
