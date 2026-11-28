package com.homeenergy.alert_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homeenergy.alert_service.entity.Alert;

public interface AlertRepository extends JpaRepository<Alert, Long>{

}
