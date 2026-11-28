package com.emcode.taskmanager.mapper;

import com.emcode.taskmanager.dto.ProjectBasicResponse;
import com.emcode.taskmanager.dto.ProjectCreateRequest;
import com.emcode.taskmanager.dto.TaskResponse;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.ProjectStatus;
import com.emcode.taskmanager.model.User;
import com.emcode.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@ExtendWith(MockitoExtension.class)
class ProjectMapperTest {

    @Mock
    TaskRepository taskRepository;
    @Mock
    TaskMapper taskMapper;

    @InjectMocks
    ProjectMapper projectMapper;

    ProjectCreateRequest projectCreateRequest;
    Project projectWithIdNull;
    Project testProject;
    User testUser;
    ProjectBasicResponse testBasicResponse;
    TaskResponse firstTaskResponse;
    TaskResponse secondTaskResponse;
    List<TaskResponse> taskResponses;

    @BeforeEach
    void setUp() {
        testUser = new User(50L, "John", "john@mail.nl", "password123", new ArrayList<>());
        projectCreateRequest = new ProjectCreateRequest("title of test object",
                "description of test object", 1L);
        testProject = new Project(5L, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser, new ArrayList<>());
        projectWithIdNull = new Project(null, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser, new ArrayList<>());
        testBasicResponse = new ProjectBasicResponse(5L, "title of test object no id",
                "description of test object no id", ProjectStatus.ACTIVE, testUser.getId());
    }

    @Test
    void toEntityShouldReturnProjectSuccessfully() {
        Project actual = projectMapper.toEntity(projectCreateRequest, new Project(), testUser);

        assertNull(actual.getId());
        assertEquals("title of test object", actual.getTitle());
        assertEquals(testUser.getId(), actual.getUser().getId());
    }

    @Test
    void toResponseShouldReturnResponseSuccessfully() {
        ProjectBasicResponse actual = projectMapper.toResponse(testProject);

        assertEquals(testProject.getId(), actual.Id());
        assertEquals(testProject.getUser().getId(), actual.userId());
        assertEquals(testProject.getStatus(), actual.status());
    }

//    @Test
//    void toDetailedResponseShouldReturnResponseWithTasksSuccessfully() {
//        firstTaskResponse = new TaskResponse(1L, "first task", "first task description",
//                TaskStatus.TODO, false, 1L);
//        secondTaskResponse = new TaskResponse(2L, "second task",
//                "second task description", TaskStatus.DOING, true, 1L);
//        taskResponses = List.of(firstTaskResponse, secondTaskResponse);
//        when(taskRepository.findAllByProjectId(testProject.getId())).thenReturn(taskResponses);
//    }

    @Test
    void update() {
    }
}