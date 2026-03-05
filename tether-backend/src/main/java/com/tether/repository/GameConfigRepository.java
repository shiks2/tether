package com.tether.repository;

import com.tether.model.GameConfig;
import com.tether.model.GameEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameConfigRepository extends JpaRepository<GameConfig, UUID> {
    Optional<GameConfig> findByProjectIdAndKeyAndEnvironment(UUID projectId, String key, GameEnvironment environment);
    List<GameConfig> findByProjectIdAndEnvironment(UUID projectId, GameEnvironment environment);
}
