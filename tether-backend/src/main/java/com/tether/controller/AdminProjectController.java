package com.tether.controller;

import com.tether.model.ApiResponse;
import com.tether.model.Project;
import com.tether.model.ProjectDto;
import com.tether.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
public class AdminProjectController {

    private final ProjectRepository projectRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectDto.Response>>> listProjects() {
        List<ProjectDto.Response> projects = projectRepository.findAll().stream()
                .map(p -> new ProjectDto.Response(p.getId(), p.getName(), p.getApiKey(), p.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(projects));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDto.Response>> createProject(@RequestBody ProjectDto.CreateRequest request) {
        Project project = new Project();
        project.setName(request.getName());
        Project saved = projectRepository.save(project);
        
        return ResponseEntity.ok(ApiResponse.success(
                new ProjectDto.Response(saved.getId(), saved.getName(), saved.getApiKey(), saved.getCreatedAt())
        ));
    }
}
