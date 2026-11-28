package com.emcode.taskmanager.mapper;

import com.emcode.taskmanager.dto.ProjectBasicResponse;
import com.emcode.taskmanager.dto.ProjectCreateRequest;
import com.emcode.taskmanager.dto.ProjectDetailedResponse;
import com.emcode.taskmanager.dto.ProjectPutRequest;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectMapper {

    private final TaskMapper taskMapper;

    public Project toEntity(ProjectCreateRequest request, User user) {
        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setUser(user);
        return project;
    }

    public ProjectBasicResponse toResponse(Project project) {
        return new ProjectBasicResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getUser().getId()
        );
    }

    public ProjectDetailedResponse toDetailedResponse(Project project) {

        return new ProjectDetailedResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getUser().getId(),
                project.getTasks().stream()
                        .map(taskMapper::toResponse)
                        .toList()
        );
    }

    public Project update(Project project, ProjectPutRequest request) {
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        return project;
    }
}
