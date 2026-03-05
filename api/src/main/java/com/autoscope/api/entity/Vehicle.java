package com.autoscope.api.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "vehicles")
@Data
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increments (1, 2, 3...)
    private Long id;

    private String modelName;
    private Integer displacementCc;
    private Double kerbWeightKg;
    private Double fuelCapacityLiters;

    // The Foreign Key: Links this Vehicle to a specific Manufacturer
    @ManyToOne
    @JoinColumn(name = "make_id", nullable = false)
    private Manufacturer manufacturer;
}