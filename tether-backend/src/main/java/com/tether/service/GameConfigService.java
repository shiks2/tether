package com.tether.service;

import com.tether.model.GameConfig;
import com.tether.model.GameEnvironment;
import com.tether.model.Project;
import com.tether.repository.GameConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameConfigService {

    private final GameConfigRepository gameConfigRepository;

    @Transactional
    @CacheEvict(value = "game_configs", key = "#project.id + '-' + #environment")
    public GameConfig updateConfig(Project project, String key, Map<String, Object> value, GameEnvironment environment) {
        Optional<GameConfig> existing = gameConfigRepository.findByProjectIdAndKeyAndEnvironment(project.getId(), key, environment);
        
        GameConfig config;
        if (existing.isPresent()) {
            config = existing.get();
            config.setValue(value);
        } else {
            config = new GameConfig();
            config.setProject(project);
            config.setKey(key);
            config.setValue(value);
            config.setEnvironment(environment);
        }
        
        log.info("Updating config for project: {}, key: {}, env: {}", project.getName(), key, environment);
        return gameConfigRepository.save(config);
    }

    @Cacheable(value = "game_configs", key = "#project.id + '-' + #environment")
    @Transactional(readOnly = true)
    public List<GameConfig> getConfigs(Project project, GameEnvironment environment) {
        log.info("Fetching configs for project: {}, env: {}", project.getName(), environment);
        return gameConfigRepository.findByProjectIdAndEnvironment(project.getId(), environment);
    }
}
