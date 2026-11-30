package com.emcode.taskmanager.mapper;

import com.emcode.taskmanager.dto.*;
import com.emcode.taskmanager.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectMapperTest {

    @Mock
    TaskMapper taskMapper;
    @InjectMocks
    ProjectMapper projectMapper;

    ProjectCreateRequest projectCreateRequest;
    Project testProject;
    Task firstTask;
    Task secondTask;
    List<Task> tasks = new ArrayList<>();
    User testUser;
    TaskResponse firstTaskResponse;
    TaskResponse secondTaskResponse;
    List<TaskResponse> taskResponses = new ArrayList<>();

    @BeforeEach
    void setUp() {
        testUser = new User(50L, "John", "john@mail.nl", "password123", new ArrayList<>());
        projectCreateRequest = new ProjectCreateRequest("title of test object",
                "description of test object", 1L);
        testProject = new Project(5L, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser, tasks);
        firstTask = new Task(1L, "first task", "first task description", TaskStatus.TODO,
                false, testProject);
        secondTask = new Task(2L, "second task", "second task description", TaskStatus.DOING,
                true, testProject);
        tasks.add(firstTask);
        tasks.add(secondTask);
    }

    @Test
    void toEntityShouldReturnProjectSuccessfully() {
        Project actual = projectMapper.toEntity(projectCreateRequest, testUser);

        assertNull(actual.getId());
        assertEquals("title of test object", actual.getTitle());
        assertEquals("description of test object", actual.getDescription());
        assertEquals(testUser.getId(), actual.getUser().getId());
    }

    @Test
    void toResponseShouldReturnResponseSuccessfully() {
        ProjectBasicResponse expected = new ProjectBasicResponse(5L, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser.getId());

        ProjectBasicResponse actual = projectMapper.toResponse(testProject);

        assertEquals(expected, actual);
    }

    @Test
    void toDetailedResponseShouldReturnResponseWithTasksSuccessfully() {
        firstTaskResponse = new TaskResponse(1L, "first task", "first task description",
                TaskStatus.TODO, false, 5L);
        secondTaskResponse = new TaskResponse(2L, "second task",
                "second task description", TaskStatus.DOING, true, 5L);
        taskResponses.add(firstTaskResponse);
        taskResponses.add(secondTaskResponse);
        ProjectDetailedResponse expected = new ProjectDetailedResponse(5L, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser.getId(), taskResponses);
        when(taskMapper.toResponse(firstTask)).thenReturn(firstTaskResponse);
        when(taskMapper.toResponse(secondTask)).thenReturn(secondTaskResponse);

        ProjectDetailedResponse actual = projectMapper.toDetailedResponse(testProject);

        assertEquals(expected, actual);
    }

    @Test
    void updateShouldReturnUpdatedProjectSuccessfully() {
        ProjectPutRequest putRequest = new ProjectPutRequest("updated title", "updated description",
                ProjectStatus.COMPLETED);

        Project actual = projectMapper.update(testProject, putRequest);

        assertEquals(5L, actual.getId());
        assertEquals("updated title", actual.getTitle());
        assertEquals("updated description", actual.getDescription());
        assertEquals(ProjectStatus.COMPLETED, actual.getStatus());
        assertEquals(testUser, actual.getUser());
        assertThat(actual.getTasks()).containsExactlyInAnyOrder(firstTask, secondTask);
    }

}