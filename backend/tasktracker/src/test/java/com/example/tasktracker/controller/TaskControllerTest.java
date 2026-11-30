package com.example.tasktracker.controller;

import com.example.tasktracker.dto.TaskCreateRequest;
import com.example.tasktracker.dto.TaskPatchRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.dto.TaskUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import com.example.tasktracker.service.ProjectService;
import com.example.tasktracker.service.TaskService;
import com.example.tasktracker.service.UserScopeService;
import com.example.tasktracker.support.SecurityTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;
    @Mock
    private ProjectService projectService;
    @Mock
    private UserScopeService userScopeService;

    @InjectMocks
    private TaskController taskController;

    private UUID actorId;
    private UUID projectId;
    private UUID taskId;
    private TaskResponse taskResponse;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        taskId = UUID.randomUUID();
        taskResponse = new TaskResponse(taskId, projectId, null, "Task", null,
                Status.TODO, Priority.MEDIUM, null, actorId, actorId, null, null);
        SecurityTestSupport.authenticateAs(actorId);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createTaskChecksProjectVisibilityAndReturnsCreated() {
        TaskCreateRequest request = new TaskCreateRequest(projectId, null, "Task", null, null, null, null);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(null);
        when(taskService.createTask(request, actorId)).thenReturn(taskResponse);

        var response = taskController.createTask(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(taskResponse);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
    }

    @Test
    void createTaskRejectsRequestWithoutJwtIdentity() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() -> taskController.createTask(
                new TaskCreateRequest(projectId, null, "Task", null, null, null, null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("current user");
    }

    @Test
    void getAllTasksForwardsFiltersAndUserScope() {
        var pageable = PageRequest.of(0, 5);
        var page = new PageImpl<>(List.of(taskResponse), pageable, 1);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getAllTasks(projectId, null, Status.TODO, "task", Priority.MEDIUM,
                pageable, actorId, actorId, false)).thenReturn(page);

        var response = taskController.getAllTasks(projectId, null, Status.TODO, "task", Priority.MEDIUM, pageable);

        assertThat(response.getBody()).isSameAs(page);
        verify(taskService).getAllTasks(projectId, null, Status.TODO, "task", Priority.MEDIUM,
                pageable, actorId, actorId, false);
    }

    @Test
    void getTaskByIdForwardsScope() {
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getTaskById(taskId, actorId, actorId, false)).thenReturn(taskResponse);

        var response = taskController.getTaskById(taskId);

        assertThat(response.getBody()).isEqualTo(taskResponse);
    }

    @Test
    void replaceTaskChecksTaskAndProjectVisibilityBeforeUpdate() {
        TaskUpdateRequest request = new TaskUpdateRequest(projectId, null, "Updated", null,
                Status.IN_PROGRESS, Priority.HIGH, null);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getTaskById(taskId, actorId, actorId, false)).thenReturn(taskResponse);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(null);
        when(taskService.replaceTask(taskId, request, actorId)).thenReturn(taskResponse);

        var response = taskController.replaceTask(taskId, request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        verify(taskService).getTaskById(taskId, actorId, actorId, false);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
        verify(taskService).replaceTask(taskId, request, actorId);
    }

    @Test
    void patchTaskUsesExistingProjectWhenPatchOmitsProjectId() {
        TaskPatchRequest request = new TaskPatchRequest(null, null, "Changed", null, null, null, null);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getTaskById(taskId, actorId, actorId, false)).thenReturn(taskResponse);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(null);
        when(taskService.patchTask(taskId, request, actorId)).thenReturn(taskResponse);

        var response = taskController.patchTask(taskId, request);

        assertThat(response.getBody()).isEqualTo(taskResponse);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
        verify(taskService).patchTask(taskId, request, actorId);
    }

    @Test
    void patchTaskChecksNewProjectWhenPatchChangesProject() {
        UUID newProjectId = UUID.randomUUID();
        TaskPatchRequest request = new TaskPatchRequest(newProjectId, null, null, null, null, null, null);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getTaskById(taskId, actorId, actorId, false)).thenReturn(taskResponse);
        when(projectService.getProjectById(newProjectId, actorId, actorId, false)).thenReturn(null);
        when(taskService.patchTask(taskId, request, actorId)).thenReturn(taskResponse);

        taskController.patchTask(taskId, request);

        verify(projectService).getProjectById(newProjectId, actorId, actorId, false);
    }

    @Test
    void deleteTaskChecksVisibilityAndReturnsNoContent() {
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(taskService.getTaskById(taskId, actorId, actorId, false)).thenReturn(taskResponse);

        var response = taskController.deleteTask(taskId);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(taskService).deleteTask(taskId);
    }
}