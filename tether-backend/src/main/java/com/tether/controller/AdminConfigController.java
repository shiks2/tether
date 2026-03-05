package com.tether.controller;

import com.tether.model.ApiResponse;
import com.tether.model.ConfigUpdateRequest;
import com.tether.model.GameConfig;
import com.tether.model.Project;
import com.tether.repository.ProjectRepository;
import com.tether.service.GameConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminConfigController {

    private final GameConfigService gameConfigService;
    private final ProjectRepository projectRepository;

    // For MVP, we pass projectId in the request or headers, or assume Single Tenant for Admin?
    // The requirement says "JWT for Admin". Let's assume the JWT subject is the admin user ID, 
    // but we need to know WHICH project they are editing. 
    // For simplicity in this phase, let's accept project_id as a query param or part of body.
    
    // Actually, looking at the requirements: "Tenant (Developer): The customer paying us." "Project (Game)".
    // A Tenant might have multiple Projects.
    // Let's assume the request comes with a Project ID to target.
    
    @PostMapping("/config")
    public ResponseEntity<ApiResponse<GameConfig>> updateConfig(
            @RequestParam UUID projectId,
            @RequestBody ConfigUpdateRequest request) {
            
        // In a real app, verify Admin has access to projectId
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        GameConfig updated = gameConfigService.updateConfig(
                project, 
                request.getKey(), 
                request.getValue(), 
                request.getEnvironment()
        );

        return ResponseEntity.ok(ApiResponse.success(updated));
    }
}
