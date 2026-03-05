package com.tether.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "steam_id", nullable = false, unique = true)
    private String steamId;

    @Column(name = "hardware_id_hash")
    private String hardwareIdHash;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastLogin = LocalDateTime.now();
    }
}
