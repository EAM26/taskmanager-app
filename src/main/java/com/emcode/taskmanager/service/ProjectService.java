package com.emcode.taskmanager.service;

import com.emcode.taskmanager.dto.*;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.mapper.ProjectMapper;
import com.emcode.taskmanager.mapper.TaskMapper;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.User;
import com.emcode.taskmanager.repository.ProjectRepository;
import com.emcode.taskmanager.repository.TaskRepository;
import com.emcode.taskmanager.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {


    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public ProjectBasicResponse createProject(ProjectCreateRequest request) {
        User user = userRepository.findById(request.userId()).orElseThrow(()->
                new RecordNotFoundException("User not found: " + request.userId()));
        Project savedProject = projectRepository.save(projectMapper.toEntity(request, new Project(), user));
        return projectMapper.toResponse(savedProject);
    }

    public ProjectBasicResponse findById(Long id) {
        Project project =  getProject(id);
        return projectMapper.toResponse(project);
    }

    public List<ProjectBasicResponse> findAll() {
        return projectRepository.findAll()
                .stream()
                .map(projectMapper:: toResponse)
                .toList();
    }

    public ProjectDetailedResponse findTasksByProjectId(Long id) {
        Project project = getProject(id);
        List<TaskResponse> taskResponses = getTaskResponsesByProjectId(id);
        return projectMapper.toDetailedResponse(project, taskResponses);
    }

    public ProjectBasicResponse replaceProject(Long id, @Valid ProjectPutRequest request) {
        Project projectToUpdate = getProject(id);
        Project updatedProject =  projectMapper.update(projectToUpdate, request);
        return projectMapper.toResponse(projectRepository.save(updatedProject));
    }

    private Project getProject(Long id) {
        return projectRepository.findById(id).orElseThrow(() ->
                new RecordNotFoundException("Project not found: " + id));
    }

    private List<TaskResponse> getTaskResponsesByProjectId(Long id) {
        return taskRepository.findAllByProjectId(id)
                .stream()
                .map(taskMapper:: toResponse)
                .toList();

    }
}
