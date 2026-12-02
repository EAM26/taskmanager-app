package com.emcode.taskmanager.service;

import com.emcode.taskmanager.dto.TaskCreateRequest;
import com.emcode.taskmanager.dto.TaskPutRequest;
import com.emcode.taskmanager.dto.TaskResponse;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.error.TaskProjectOwnerMismatchException;
import com.emcode.taskmanager.mapper.TaskMapper;
import com.emcode.taskmanager.model.*;
import com.emcode.taskmanager.repository.ProjectRepository;
import com.emcode.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ProjectService projectService;

    @Mock
    TaskMapper taskMapper;

    @InjectMocks
    TaskService taskService;

    User user;
    User secondUser;
    Project project;
    Project secondProject;
    Project projectSecondUser;
    TaskCreateRequest taskCreateRequest;
    Task task;
    Task updatedTask;
    TaskResponse taskResponse;
    List<Task> tasks = new ArrayList<>();
    List<TaskResponse> taskResponses = new ArrayList<>();

    @BeforeEach
    void setUp() {
        user = new User(1L, "jan", "jan@mail.nl", "password123", new ArrayList<>());
        secondUser = new User(2L, "piet", "piet@mail.nl", "password123", new ArrayList<>());
        project = new Project(5L, "title of project", "description of project", ProjectStatus.ACTIVE,
                user, tasks);
        secondProject = new Project(6L, "title of second project", "description of second project", ProjectStatus.ACTIVE,
                user, new ArrayList<>());
        projectSecondUser = new Project(7L, "title", "description", ProjectStatus.ACTIVE,
                secondUser, new ArrayList<>());
        taskCreateRequest = new TaskCreateRequest("title of task", "description of task",
                project.getId());
        task = new Task(10L, "title of task", "description of task",
                TaskStatus.TODO, false, project);
        updatedTask = new Task(10L, "updated title", "updated description", TaskStatus.DONE,
                true, secondProject);
        taskResponse = new TaskResponse(10L, "title of task", "description of task",
                TaskStatus.TODO, false, project.getId());
    }


    @Test
    void createTaskShouldCreateResponseSuccessfully() {
        when(projectRepository.findById(taskCreateRequest.projectId())).thenReturn(Optional.of(project));
        when(taskMapper.toEntity(taskCreateRequest, project)).thenReturn(task);
        when(taskRepository.save(task)).thenReturn(task);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse actual = taskService.createTask(taskCreateRequest);

        assertEquals(taskCreateRequest.title(), actual.title());
        assertEquals(taskCreateRequest.description(), actual.description());
        assertEquals(taskCreateRequest.projectId(), actual.projectId());
        assertFalse(actual.isArchived());
        assertEquals(TaskStatus.TODO, actual.status());
        assertEquals(10L, actual.id());
    }

    @Test
    void findByIdShouldReturnResponseSuccessfully() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);

        TaskResponse actual = taskService.findById(10L);

        assertEquals(10L, actual.id());
        assertEquals("title of task", actual.title());
        assertEquals("description of task", actual.description());
        assertEquals(TaskStatus.TODO, actual.status());
        assertFalse(actual.isArchived());
        assertEquals(5L, actual.projectId());
    }

    @Test
    void findByIdShouldThrowRecordNotFoundException() {
        Long fakeTaskId = 1000L;
        when(taskRepository.findById(fakeTaskId)).thenReturn(Optional.empty());

        RecordNotFoundException exception = assertThrows(RecordNotFoundException.class, () ->
                taskService.findById(fakeTaskId));

        verify(taskRepository).findById(fakeTaskId);
        assertEquals("Task not found: 1000", exception.getMessage());
    }

    @Test
    void findAllShouldReturnListOfTwoResponsesSuccessfully() {
        Task secondTask = new Task(11L, "title second task", "description second task",
                TaskStatus.TODO, false, project);
        TaskResponse secondResponse = new TaskResponse(11L, "title second task",
                "description second task", TaskStatus.TODO, false, project.getId());
        tasks.add(task);
        tasks.add(secondTask);

        when(taskRepository.findAll()).thenReturn(tasks);
        when(taskMapper.toResponse(task)).thenReturn(taskResponse);
        when(taskMapper.toResponse(secondTask)).thenReturn(secondResponse);

        List<TaskResponse> actual = taskService.findAll();

        assertEquals(2, actual.size());
        assertThat(actual).containsExactlyInAnyOrder(taskResponse, secondResponse);

    }

    @Test
    void replaceTaskShouldReturnUpdatedResponseSuccessfully() {
        TaskPutRequest updatedRequest = new TaskPutRequest("updated title", "updated description",
                TaskStatus.DONE, true, 6L);

        TaskResponse updatedResponse = new TaskResponse(10L, "updated title", "updated description",
                TaskStatus.DONE, true, 6L);
        when(projectRepository.findById(6L)).thenReturn(Optional.of(secondProject));
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskMapper.update(task, updatedRequest, secondProject)).thenReturn(updatedTask);
        when(taskRepository.save(updatedTask)).thenReturn(updatedTask);
        when(taskMapper.toResponse(updatedTask)).thenReturn(updatedResponse);

        TaskResponse actual = taskService.replaceTask(10L, updatedRequest);

        assertEquals(10L, actual.id());
        assertEquals("updated title", actual.title());
        assertEquals("updated description", actual.description());
        assertEquals(TaskStatus.DONE, actual.status());
        assertTrue(actual.isArchived());
        assertEquals(secondProject.getId(), actual.projectId());
    }

    @Test
    void replaceTaskShouldThrowTaskProjectOwnerMismatchException() {
        TaskPutRequest putRequestWrongUser = new TaskPutRequest("updated title", "updated description",
                TaskStatus.DONE, true, 7L);
        when(projectRepository.findById(7L)).thenReturn(Optional.of(projectSecondUser));
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        TaskProjectOwnerMismatchException exception = assertThrows(TaskProjectOwnerMismatchException.class, () ->
                taskService.replaceTask(task.getId(), putRequestWrongUser));

        verify(taskRepository, never()).save(any());
    }

    //    Private method tests

    @Test
    void testPrivateMethod_checkUserMatchSuccessfully() throws NoSuchMethodException {
        Method checkUserMatch = TaskService.class.getDeclaredMethod("checkUserMatch", Project.class, Task.class);
        checkUserMatch.setAccessible(true);

        assertDoesNotThrow(() -> checkUserMatch.invoke(taskService, project, updatedTask));
    }


    @Test
    void testPrivateMethod_checkUserMatchThrowsTaskProjectOwnerMismatchException() throws NoSuchMethodException {
        Task updatedTaskWrongUser = new Task(11L, "updated title", "updated description", TaskStatus.DONE,
                true, projectSecondUser);
        Method checkUserMatch = TaskService.class.getDeclaredMethod("checkUserMatch", Project.class, Task.class);
        checkUserMatch.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () ->
                checkUserMatch.invoke(taskService, project, updatedTaskWrongUser));
        assertInstanceOf(TaskProjectOwnerMismatchException.class, exception.getCause());
        assertEquals("Cannot move task to a project owned by another user", exception.getCause().getMessage());
    }

    @Test
    void testPrivateMethod_getTaskSuccessfully() throws NoSuchMethodException, InvocationTargetException,
            IllegalAccessException {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        Method getTask = TaskService.class.getDeclaredMethod("getTask", Long.class);
        getTask.setAccessible(true);

        Task actual = (Task) getTask.invoke(taskService, 10L);

        verify(taskRepository).findById(10L);
        assertEquals(task, actual);
    }

    @Test
    void testPrivateMethod_throwsRecordNotFoundException() throws NoSuchMethodException {
        Long fakeTaskId = 1000L;
        when(taskRepository.findById(fakeTaskId)).thenReturn(Optional.empty());
        Method getTask = TaskService.class.getDeclaredMethod("getTask", Long.class);
        getTask.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () ->
                getTask.invoke(taskService, fakeTaskId));
        assertInstanceOf(RecordNotFoundException.class, exception.getCause());
        verify(taskRepository).findById(fakeTaskId);
        assertEquals("Task not found: 1000", exception.getCause().getMessage());
    }

    @Test
    void testPrivateMethod_getProjectSuccessfully() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(projectRepository.findById(5L)).thenReturn(Optional.of(project));
        Method getProject = TaskService.class.getDeclaredMethod("getProject", Long.class);
        getProject.setAccessible(true);

        Project actual = (Project) getProject.invoke(taskService, 5L);

        verify(projectRepository, times(1)).findById(5L);
        assertEquals(project, actual);
    }

    @Test
    void testPrivateMethod_getProjectThrowsRecordNotFoundException() throws NoSuchMethodException {
        Long fakeProjectId = 1000L;
        when(projectRepository.findById(fakeProjectId)).thenReturn(Optional.empty());
        Method getProject = TaskService.class.getDeclaredMethod("getProject", Long.class);
        getProject.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                () -> getProject.invoke(taskService, 1000L));

        assertInstanceOf(RecordNotFoundException.class, exception.getCause());
        verify(projectRepository, times(1)).findById(fakeProjectId);
        assertEquals("Project not found: 1000", exception.getCause().getMessage());
    }
}