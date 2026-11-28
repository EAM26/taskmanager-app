package com.emcode.taskmanager.mapper;

import com.emcode.taskmanager.dto.*;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProjectMapper {

    public Project toEntity(ProjectCreateRequest request, Project project, User user) {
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

    public ProjectDetailedResponse toDetailedResponse(Project project, List<TaskResponse> taskResponses) {

        return new ProjectDetailedResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getUser().getId(),
                taskResponses
        );
    }

    public Project update(Project project, @Valid ProjectPutRequest request) {
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        return project;
    }
}
