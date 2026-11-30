package com.emcode.taskmanager.controller;

import com.emcode.taskmanager.dto.*;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.model.*;
import com.emcode.taskmanager.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProjectService projectService;

    User user;
    Project project;
    List<Project> projects = new ArrayList<>();
    ProjectBasicResponse response;
    List<ProjectBasicResponse> basicResponses = new ArrayList<>();
    ProjectPutRequest updateRequest;

    @BeforeEach
    void setUp() {
        user = new User(1L, "john", "john@mail.nl", "password123", projects);
        project = new Project(5L, "Learn Chinese", "Follow youtube videos on chinese",
                ProjectStatus.ACTIVE, user, new ArrayList<>());
        projects.add(project);
        response = new ProjectBasicResponse(5L, "Learn Chinese", "Follow youtube videos on chinese",
                ProjectStatus.ACTIVE, 1L);
        basicResponses.add(response);
        updateRequest = new ProjectPutRequest("Cooking course",
                "Follow italian cooking course", ProjectStatus.COMPLETED);
    }

    @Test
    void getSingleProjectByIdShouldReturnProjectResponseSuccessfully() throws Exception {
        when(projectService.findById(5L)).thenReturn(response);

        mvc.perform(get("/api/projects/{id}", 5L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(5L))
                .andExpect(jsonPath("$.title").value("Learn Chinese"))
                .andExpect(jsonPath("$.description").value("Follow youtube videos on chinese"))
                .andExpect(jsonPath("$.status").value(ProjectStatus.ACTIVE.toString()))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    void getSingleProjectByIdShouldThrowRecordNotFoundException() throws Exception {
        when(projectService.findById(1000L)).thenThrow(new RecordNotFoundException("Project not found: 1000"));

        mvc.perform(get("/api/projects/{id}", 1000L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Project not found: 1000"));

    }

    @Test
    void getAllProjectsShouldReturnListOfProjectResponseSuccessfully() throws Exception {
        ProjectBasicResponse secondResponse = new ProjectBasicResponse(10L, "Learn to code",
                "Long term project to learn basic coding", ProjectStatus.ACTIVE, 1L);
        basicResponses.add(secondResponse);
        when(projectService.findAll()).thenReturn(basicResponses);

        mvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(5, 10)));

    }

    @Test
    void createProjectShouldReturnResponseSuccessfully() throws Exception {
        ProjectCreateRequest request = new ProjectCreateRequest("Learn Chinese",
                "Follow youtube videos on chinese", 1L);
        when(projectService.createProject(request)).thenReturn(response);

        mvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Learn Chinese",
                                 "description": "Follow youtube videos on chinese",
                                 "userId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/projects/5"))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Learn Chinese"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void createProjectShouldThrowMethodArgumentNotValidException() throws Exception {
        mvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "",
                                 "description": "Follow youtube videos on chinese",
                                 "userId": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "title: must not be blank, title: size must be between 1 and 50"))
                .andExpect(result ->
                        assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException()))
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    void createProjectWithNonExistingUserShouldThrowRecordNotFoundException() throws Exception {
        ProjectCreateRequest request = new ProjectCreateRequest("Learn Chinese",
                "Follow youtube videos on chinese", 2L);
        when(projectService.createProject(request))
                .thenThrow(new RecordNotFoundException("User not found: " + request.userId()));

        mvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Learn Chinese",
                                 "description": "Follow youtube videos on chinese",
                                 "userId": 2}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User not found: 2"))
                .andExpect(jsonPath("$.title").value("Not Found"));
//
    }

    @Test
    void getTasksByProjectIdShouldReturnDetailedResponseSuccessfully() throws Exception {
        TaskResponse firstTask = new TaskResponse(10L, "books", "buy books in bookstore",
                TaskStatus.TODO, false, project.getId());
        TaskResponse secondTask = new TaskResponse(11L, "mp3", "listen to spotify", TaskStatus.TODO,
                false, project.getId());
        List<TaskResponse> taskResponses = new ArrayList<>(List.of(firstTask, secondTask));
        ProjectDetailedResponse detailedResponse = new ProjectDetailedResponse(5L, "Learn Chinese",
                "Follow youtube videos on chinese", ProjectStatus.ACTIVE, user.getId(), taskResponses);
        when(projectService.findTasksByProjectId(5L)).thenReturn(detailedResponse);

        mvc.perform(get("/api/projects/{id}/tasks", 5L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks", hasSize(2)))
                .andExpect(jsonPath("$.title").value("Learn Chinese"))
                .andExpect(jsonPath("$.tasks[*].id", containsInAnyOrder(10, 11)));
    }


    @Test
    void replaceProjectShouldReturnUpdatedProjectResponseSuccessfully() throws Exception {
        ProjectBasicResponse updatedResponse = new ProjectBasicResponse(5L, "Cooking course",
                "Follow italian cooking course", ProjectStatus.COMPLETED, 1L);
        when(projectService.replaceProject(5L, updateRequest)).thenReturn(updatedResponse);

        mvc.perform(put("/api/projects/{id}", 5L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                 "title": "Cooking course",
                                 "description": "Follow italian cooking course",
                                 "status": "COMPLETED"
                                 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Cooking course"))
                .andExpect(jsonPath("$.description").value("Follow italian cooking course"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void replaceProjectNonExistingProjectShouldThrowRecordNotFoundException() throws Exception {
        Long fakeProjectId = 1000L;
        when(projectService.replaceProject(fakeProjectId, updateRequest))
                .thenThrow(new RecordNotFoundException("Project not found: 1000"));

        mvc.perform(put("/api/projects/{id}", fakeProjectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                 "title": "Cooking course",
                                 "description": "Follow italian cooking course",
                                 "status": "COMPLETED"
                                 }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Project not found: 1000"));
    }

}