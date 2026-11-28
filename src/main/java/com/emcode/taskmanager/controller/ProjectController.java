package com.emcode.taskmanager.controller;

import com.emcode.taskmanager.dto.ProjectCreateRequest;
import com.emcode.taskmanager.dto.ProjectDetailedResponse;
import com.emcode.taskmanager.dto.ProjectPutRequest;
import com.emcode.taskmanager.dto.ProjectBasicResponse;
import com.emcode.taskmanager.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectBasicResponse> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        ProjectBasicResponse response = projectService.createProject(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/projects/{id}")
                .buildAndExpand(response.Id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectBasicResponse> getSingleProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectBasicResponse> replaceProject(@PathVariable Long id,
                                                               @Valid @RequestBody ProjectPutRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<ProjectDetailedResponse> getTasksByProjectId(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findTasksByProjectId(id));
    }

    @GetMapping
    public ResponseEntity<List<ProjectBasicResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.findAll());
    }
}
