package com.emcode.taskmanager.service;

import com.emcode.taskmanager.dto.*;
import com.emcode.taskmanager.error.RecordNotFoundException;
import com.emcode.taskmanager.mapper.ProjectMapper;
import com.emcode.taskmanager.model.Project;
import com.emcode.taskmanager.model.ProjectStatus;
import com.emcode.taskmanager.model.Task;
import com.emcode.taskmanager.model.User;
import com.emcode.taskmanager.repository.ProjectRepository;
import com.emcode.taskmanager.repository.UserRepository;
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
class ProjectServiceTest {

    @Mock
    ProjectRepository projectRepository;
    @Mock
    ProjectMapper projectMapper;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    ProjectService projectService;

    User testUser;
    ProjectCreateRequest testProjectCreateRequest;
    ProjectPutRequest projectPutRequest;
    Project testProject;
    Project projectIdNull;
    Project updatedProject;
    ProjectBasicResponse testProjectBasicResponse;
    ProjectBasicResponse updatedResponse;
    List<Project> projects = new ArrayList<>();
    List<Task> tasks = new ArrayList<>();
    List<TaskResponse> taskResponses = new ArrayList<>();
    ProjectDetailedResponse projectDetailedResponse;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "user_username", "user_email", "user_password", projects);
        testProjectCreateRequest = new ProjectCreateRequest("title of project", "description of project",
                1L);
        testProject = new Project(1L, "title of project", "description of project",
                ProjectStatus.ACTIVE, testUser, new ArrayList<>());
        projectIdNull = new Project(null, "title of project", "description of project",
                ProjectStatus.ACTIVE, testUser, new ArrayList<>());
        testProjectBasicResponse = new ProjectBasicResponse(1L, "title of project",
                "description of project", ProjectStatus.ACTIVE, testUser.getId());
        projectPutRequest = new ProjectPutRequest("updated project", "description of updated project",
                ProjectStatus.COMPLETED);
        updatedProject = new Project(1L, "updated project", "description of updated project",
                ProjectStatus.COMPLETED, testUser, tasks);
        updatedResponse = new ProjectBasicResponse(1L, "updated project",
                "description of updated project", ProjectStatus.COMPLETED, testUser.getId());
    }

    @Test
    void createProjectAndShouldReturnResponseSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(projectMapper.toEntity(testProjectCreateRequest, testUser)).thenReturn(projectIdNull);
        when(projectRepository.save(projectIdNull)).thenReturn(testProject);
        when(projectMapper.toResponse(testProject)).thenReturn(testProjectBasicResponse);

        ProjectBasicResponse actual = projectService.createProject(testProjectCreateRequest);

        verify(projectRepository, times(1)).save(projectIdNull);
        assertEquals(testProjectBasicResponse, actual);
    }

    @Test
    void createProjectWithFakeUserIdShouldThrowRecordNotFoundException() {
        Long fakeUserId = 1000L;
        ProjectCreateRequest fakeProjectRequest = new ProjectCreateRequest("title of project",
                "description of project", fakeUserId);

        RecordNotFoundException actualException = assertThrows(RecordNotFoundException.class, () ->
                projectService.createProject(fakeProjectRequest));

        assertEquals("User not found: 1000", actualException.getMessage());
        verify(projectRepository, never()).save(any());
    }

    @Test
    void findByIdShouldReturnProjectSuccessfully() {
        Long projectId = 1L;
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(testProject));
        when(projectMapper.toResponse(testProject)).thenReturn(testProjectBasicResponse);

        ProjectBasicResponse actual = projectService.findById(projectId);

        assertEquals(testProjectBasicResponse, actual);
    }

    @Test
    void findByIdShouldThrowRecordNotFoundException() {
        Long illegalId = 1000L;
        when(projectRepository.findById(illegalId)).thenReturn(Optional.empty());

        RecordNotFoundException actualException = assertThrows(RecordNotFoundException.class, () -> projectService.findById(illegalId));

        assertEquals("Project not found: 1000", actualException.getMessage());
        verify(projectRepository).findById(illegalId);
    }

    @Test
    void findAllShouldReturnListWithTwoProjectsSuccessfully() {
        Project testProjectTwo = new Project(2L, "my second project", "description of second project",
                ProjectStatus.COMPLETED, testUser, new ArrayList<>());
        ProjectBasicResponse secondTestProjectBasicResponse = new ProjectBasicResponse(
                2L, "my second project", "description of second project",
                ProjectStatus.COMPLETED, testUser.getId());
        when(projectRepository.findAll()).thenReturn(new ArrayList<>(List.of(testProject, testProjectTwo)));
        when(projectMapper.toResponse(testProject)).thenReturn(testProjectBasicResponse);
        when(projectMapper.toResponse(testProjectTwo)).thenReturn(secondTestProjectBasicResponse);

        List<ProjectBasicResponse> actual = projectService.findAll();

        assertThat(actual).containsExactlyInAnyOrder(testProjectBasicResponse, secondTestProjectBasicResponse);
    }

    @Test
    void findTasksByProjectIdShouldReturnResponseSuccessfully() {
        projectDetailedResponse = new ProjectDetailedResponse(testProject.getId(), testProject.getTitle(),
                testProject.getDescription(), testProject.getStatus(), testProject.getUser().getId(), taskResponses);
        when(projectRepository.findById(testProject.getId())).thenReturn(Optional.of(testProject));
        when(projectMapper.toDetailedResponse(testProject)).thenReturn(projectDetailedResponse);

        ProjectDetailedResponse actual = projectService.findTasksByProjectId(testProject.getId());

        assertEquals(projectDetailedResponse, actual);
    }

    @Test
    void replaceProjectShouldReturnResponseSuccessfully() {
        when(projectRepository.findById(testProject.getId())).thenReturn(Optional.of(testProject));
        when(projectMapper.update(testProject, projectPutRequest)).thenReturn(updatedProject);
        when(projectRepository.save(updatedProject)).thenReturn(updatedProject);
        when(projectMapper.toResponse(updatedProject)).thenReturn(updatedResponse);

        ProjectBasicResponse actual = projectService.replaceProject(1L, projectPutRequest);

        verify(projectRepository, times(1)).save(updatedProject);
        assertEquals(updatedResponse, actual);
    }

    @Test
    void replaceProjectShouldThrowRecordNotFoundException() {
        Long fakeProjectId = 1000L;
        when(projectRepository.findById(fakeProjectId)).thenReturn(Optional.empty());

        RecordNotFoundException actualException = assertThrows(RecordNotFoundException.class, () ->
                projectService.replaceProject(fakeProjectId, projectPutRequest));

        verify(projectRepository).findById(fakeProjectId);
        verify(projectRepository, never()).save(any());
        assertEquals("Project not found: 1000", actualException.getMessage());
    }

    @Test
    void testPrivateMethod_getProjectSuccessfully() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        Method getProject = ProjectService.class.getDeclaredMethod("getProject", Long.class);
        getProject.setAccessible(true);

        Project actual = (Project) getProject.invoke(projectService, 1L);

        verify(projectRepository, times(1)).findById(1L);
        assertEquals(testProject, actual);
    }

    @Test
    void testPrivateMethod_getProjectThrowsRecordNotFoundException() throws NoSuchMethodException {
        Long fakeProjectId = 1000L;
        when(projectRepository.findById(fakeProjectId)).thenReturn(Optional.empty());
        Method getProject = ProjectService.class.getDeclaredMethod("getProject", Long.class);
        getProject.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                () -> getProject.invoke(projectService, 1000L));
        assertInstanceOf(RecordNotFoundException.class, exception.getCause());
        verify(projectRepository, times(1)).findById(fakeProjectId);
        assertEquals("Project not found: 1000", exception.getCause().getMessage());
    }
}
