package com.autoscope.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autoscope.api.entity.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
}
