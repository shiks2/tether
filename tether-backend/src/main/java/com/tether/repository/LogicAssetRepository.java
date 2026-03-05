package com.tether.repository;

import com.tether.model.LogicAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LogicAssetRepository extends JpaRepository<LogicAsset, UUID> {
    Optional<LogicAsset> findByProjectIdAndAssetId(UUID projectId, String assetId);
}
