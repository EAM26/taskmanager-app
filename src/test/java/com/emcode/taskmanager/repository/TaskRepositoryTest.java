package com.emcode.taskmanager.repository;

import com.emcode.taskmanager.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    UserRepository userRepository;
    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    TestEntityManager entityManager;

    User user;
    Project javaProject;
    Project djangoProject;
    Task firstTask;
    Task secondTask;

    @BeforeEach
    void setUp() {
        user = entityManager.persist(new User(null, "john", "john@mail.nl", "password123",
                new ArrayList<>()));
        javaProject = entityManager.persist(new Project(null, "study spring boot",
                "learn about all spring boot techniques",
                ProjectStatus.ACTIVE, user, new ArrayList<>()));
        djangoProject = entityManager.persist(new Project(null, "study django",
                "learn about all django techniques", ProjectStatus.ACTIVE, user, new ArrayList<>()));
        firstTask = entityManager.persist(new Task(null, "unit test",
                "create a unit repository test", TaskStatus.TODO, false, javaProject));
        secondTask = entityManager.persist(new Task(null, "docker",
                "create a docker image and container", TaskStatus.TODO, false, javaProject));
        entityManager.flush();
        entityManager.clear();
    }


    @Test
    void findAllByProjectIdShouldReturnOnlyTasksOfRequestedProject() {
        Task djangoTask = entityManager.persist(new Task(null, "django security",
                "study security measures", TaskStatus.TODO, false, djangoProject));
        entityManager.flush();
        entityManager.clear();

        List<Task> actual = taskRepository.findAllByProjectId(javaProject.getId());

        assertThat(actual).hasSize(2);
        assertThat(actual)
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder(firstTask.getTitle(), secondTask.getTitle());
    }

    @Test
    void findAllByProjectIdShouldReturnEmptyList() {

        List<Task> actual = taskRepository.findAllByProjectId(djangoProject.getId());

        assertThat(actual).isEmpty();
    }
}