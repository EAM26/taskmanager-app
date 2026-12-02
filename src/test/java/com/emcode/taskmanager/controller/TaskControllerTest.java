package com.emcode.taskmanager.controller;

import com.emcode.taskmanager.dto.TaskCreateRequest;
import com.emcode.taskmanager.dto.TaskPutRequest;
import com.emcode.taskmanager.dto.TaskResponse;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.error.TaskProjectOwnerMismatchException;
import com.emcode.taskmanager.model.*;
import com.emcode.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TaskService taskService;

    User user;
    Project project;
    List<Project> projectList = new ArrayList<>();
    TaskCreateRequest taskCreateRequest;
    Task task;
    TaskResponse taskResponse;
    List<Task> taskList = new ArrayList<>();
    List<TaskResponse> taskResponseList = new ArrayList<>();


    @BeforeEach
    void setUp() {
        user = new User(1L, "john", "john@mail.nl", "password123", projectList);
        project = new Project(5L, "read books", "improve my reading capability", ProjectStatus.ACTIVE,
                user, taskList);
        projectList.add(project);
        task = new Task(10L, "buy books", "check bookstores for books",
                TaskStatus.TODO, false, project);
        taskList.add(task);
        taskResponse = new TaskResponse(10L, "buy books", "check bookstores for books",
                TaskStatus.TODO, false, 5L);
        taskResponseList.add(taskResponse);
    }

    @Test
    void createTaskAndReturnResponseSuccessfully() throws Exception {
        taskCreateRequest = new TaskCreateRequest("buy books", "check bookstores for books", 5L);
        when(taskService.createTask(taskCreateRequest)).thenReturn(taskResponse);

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                        {
                                        "title":"buy books",
                                        "description":  "check bookstores for books",
                                        "projectId": 5
                                        }
                                        """
                        ))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tasks/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("buy books"))
                .andExpect(jsonPath("$.description").value("check bookstores for books"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.isArchived").value(false))
                .andExpect(jsonPath("$.projectId").value(5));
    }

    @Test
    void createTaskWithBlankTitleShouldThrowMethodArgumentNotValidException() throws Exception {

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                        {
                                        "title":"   ",
                                        "description":  "check bookstores for books",
                                        "projectId": 5
                                        }
                                        """
                        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("title: must not be blank"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"));

        verify(taskService, never()).createTask(any());
    }

    @Test
    void getSingleTaskByIdShouldReturnResponseSuccessfully() throws Exception {
        when(taskService.findById(10L)).thenReturn(taskResponse);

        mvc.perform(get("/api/tasks/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.title").value("buy books"))
                .andExpect(jsonPath("$.description").value("check bookstores for books"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.isArchived").value(false))
                .andExpect(jsonPath("$.projectId").value(5L));
    }

    @Test
    void getSingleTaskByIdShouldThrowRecordNotFoundException() throws Exception {
        Long fakeTaskId = 1000L;
        when(taskService.findById(fakeTaskId)).thenThrow(new RecordNotFoundException("Task not found: " + fakeTaskId));

        mvc.perform(get("/api/tasks/{id}", fakeTaskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Task not found: 1000"))
                .andExpect(jsonPath("$.status").value(404));
    }


    @Test
    void replaceTaskShouldReturnResponseSuccessfully() throws Exception {
        TaskPutRequest putRequest = new TaskPutRequest("updated task title",
                "updated task description", TaskStatus.DOING, false, 5L);
        TaskResponse updatedResponse = new TaskResponse(10L, "updated task title",
                "updated task description", TaskStatus.DOING, false, 5L);
        when(taskService.replaceTask(10L, putRequest)).thenReturn(updatedResponse);

        mvc.perform(put("/api/tasks/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                           {
                                            "title": "updated task title",
                                            "description": "updated task description",
                                            "status": "DOING",
                                            "isArchived": false,
                                            "projectId": 5
                                           }
                                        """
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.title").value(updatedResponse.title()))
                .andExpect(jsonPath("$.description").value(updatedResponse.description()))
                .andExpect(jsonPath("$.status").value(updatedResponse.status().toString()))
                .andExpect(jsonPath("$.isArchived").value(updatedResponse.isArchived()))
                .andExpect(jsonPath("$.projectId").value(5L));
    }
    @Test
    void replaceTaskWithBlankTitleThrowsMethodArgumentNotValidException() throws Exception {
        mvc.perform(put("/api/tasks/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                           {
                                            "title": "   ",
                                            "description": "updated task description",
                                            "status": "DOING",
                                            "isArchived": false,
                                            "projectId": 5
                                           }
                                        """
                        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("title: must not be blank"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void replaceTaskWithWrongProjectUserThrowsTaskProjectUserMismatchException() throws Exception {
        TaskPutRequest badPutRequest = new TaskPutRequest("updated task title",
                "updated task description", TaskStatus.DOING, false, 6L);
        when(taskService.replaceTask(10L, badPutRequest)).thenThrow(new TaskProjectOwnerMismatchException());

        mvc.perform(put("/api/tasks/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                           {
                                            "title": "updated task title",
                                            "description": "updated task description",
                                            "status": "DOING",
                                            "isArchived": false,
                                            "projectId": 6
                                           }
                                        """
                        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").
                        value("Cannot move task to a project owned by another user"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllTasksShouldReturnListOfTwoResponsesSuccessfully() throws Exception {
        TaskResponse secondTaskResponse = new TaskResponse(11L, "buy pen", "check bookstores for pens",
                TaskStatus.TODO, false, 5L);
        taskResponseList.add(secondTaskResponse);
        when(taskService.findAll()).thenReturn(taskResponseList);

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(10, 11)));
    }
}