package com.autoscope.api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
@Entity
@Table(name = "manufacturers")
@Data
public class Manufacturer {
    @Id
    private Integer makeId;
    private String makeName;
}
