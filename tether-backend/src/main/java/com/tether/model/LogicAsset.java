package com.tether.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "logic_assets", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"project_id", "asset_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class LogicAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "asset_id", nullable = false)
    private String assetId;

    @Column(nullable = false, columnDefinition = "text") // Text to store base64 encrypted string or large blob
    private String payload;

    @Column(name = "required_dlc_id")
    private String requiredDlcId;

}
