package com.emcode.taskmanager.service;

import com.emcode.taskmanager.dto.TaskCreateRequest;
import com.emcode.taskmanager.dto.TaskPutRequest;
import com.emcode.taskmanager.dto.TaskResponse;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.error.TaskProjectOwnerMismatchException;
import com.emcode.taskmanager.mapper.TaskMapper;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.Task;
import com.emcode.taskmanager.repository.ProjectRepository;
import com.emcode.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final ProjectRepository projectRepository;

    public TaskResponse createTask(TaskCreateRequest request) {
        Project project = getProject(request.projectId());
        Task savedTask = taskRepository.save(taskMapper.toEntity(request, project));
        return taskMapper.toResponse(savedTask);
    }

    public TaskResponse findById(Long id) {
        Task task = getTask(id);
        return taskMapper.toResponse(task);
    }

    public List<TaskResponse> findAll() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public TaskResponse replaceTask(Long id, TaskPutRequest request) {
        Project project = getProject(request.projectId());
        Task taskToUpdate = getTask(id);
        checkUserMatch(project, taskToUpdate);
        Task updatedTask = taskMapper.update(taskToUpdate, request, project);
        return taskMapper.toResponse(taskRepository.save(updatedTask));
    }

    private void checkUserMatch(Project project, Task taskToUpdate) {
        if(!project.getUser().equals(taskToUpdate.getProject().getUser()) ){
            throw new TaskProjectOwnerMismatchException();
        }
    }

    private Task getTask(Long id) {
        return taskRepository.findById(id).orElseThrow(() ->
                new RecordNotFoundException("Task not found: " + id));
    }

    private Project getProject(Long projectId) {
        return projectRepository.findById(projectId).orElseThrow(() ->
                new RecordNotFoundException("Project not found: " + projectId));
    }
}
