package com.emcode.taskmanager.mapper;

import com.emcode.taskmanager.dto.TaskCreateRequest;
import com.emcode.taskmanager.dto.TaskPutRequest;
import com.emcode.taskmanager.dto.TaskResponse;
import com.emcode.taskmanager.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperTest {

    TaskMapper taskMapper;

    User user;
    Project project;
    TaskCreateRequest createTaskRequest;
    Task task;


    @BeforeEach
    void setUp() {
        taskMapper = new TaskMapper();
        user = new User(1L, "jan", "jan@mail.nl", "password123", new ArrayList<>());
        project = new Project(5L, "title of project", "description of project", ProjectStatus.ACTIVE,
                user, new ArrayList<>());
        task = new Task(10L, "title create request", "description create request",
                TaskStatus.TODO, false, project);
    }

    @Test
    void toEntityShouldReturnTasksSuccessfully() {
        createTaskRequest = new TaskCreateRequest("title create request", "description create request",
                5L);

        Task actual =  taskMapper.toEntity(createTaskRequest, project);

        assertNull(actual.getId());
        assertEquals(5L, actual.getProject().getId());
        assertEquals("title create request", actual.getTitle());
        assertEquals("description create request", actual.getDescription());
        assertEquals(TaskStatus.TODO, actual.getStatus());
    }

    @Test
    void toResponseShouldReturnResponseSuccessfully() {
        TaskResponse actual = taskMapper.toResponse(task);

        assertEquals(10L, actual.id());
        assertEquals("title create request", actual.title());
        assertEquals("description create request", actual.description());
        assertEquals(TaskStatus.TODO, actual.status());
        assertFalse(actual.isArchived());
        assertEquals(5L, actual.projectId());
    }

    @Test
    void updateShouldReturnTaskSuccessfully() {
        Project secondProject = new Project(6L, "title of secondProject",
                "description of secondProject", ProjectStatus.ACTIVE, user, new ArrayList<>());
        TaskPutRequest updateRequest = new TaskPutRequest("updated title", "updated description",
                TaskStatus.DOING,true, secondProject.getId());

        Task actual = taskMapper.update(task, updateRequest, secondProject);

        assertEquals(10L, actual.getId());
        assertEquals("updated title", actual.getTitle());
        assertEquals("updated description", actual.getDescription());
        assertEquals(TaskStatus.DOING, actual.getStatus());
        assertTrue(actual.isArchived());
        assertEquals(6L, actual.getProject().getId());
    }
}