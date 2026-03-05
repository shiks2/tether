package com.tether.controller;

import com.tether.model.ApiResponse;
import com.tether.model.GameConfig;
import com.tether.model.GameEnvironment;
import com.tether.model.Project;
import com.tether.service.GameConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
public class ClientConfigController {

    private final GameConfigService gameConfigService;

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<List<GameConfig>>> getConfigs(
            Authentication authentication,
            @RequestParam(defaultValue = "PROD") GameEnvironment environment) {
        
        // Automation verified by API Key filter puts Project in Authentication
        Project project = (Project) authentication.getPrincipal(); 

        List<GameConfig> configs = gameConfigService.getConfigs(project, environment);
        return ResponseEntity.ok(ApiResponse.success(configs));
    }
}
