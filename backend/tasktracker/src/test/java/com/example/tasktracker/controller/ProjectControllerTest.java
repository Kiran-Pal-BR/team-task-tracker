package com.example.tasktracker.controller;

import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.service.ProjectMemberService;
import com.example.tasktracker.service.ProjectService;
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
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;
    @Mock
    private ProjectMemberService projectMemberService;
    @Mock
    private UserScopeService userScopeService;

    @InjectMocks
    private ProjectController projectController;

    private UUID actorId;
    private UUID projectId;
    private ProjectResponse projectResponse;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        projectResponse = new ProjectResponse(projectId, "Project", "Description", actorId, actorId, null, null);
        SecurityTestSupport.authenticateAs(actorId);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createProjectReturnsCreatedAndAddsCreatorAsMember() {
        ProjectRequest request = new ProjectRequest("Project", "Description");
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(projectService.createProject(request, actorId)).thenReturn(projectResponse);

        var response = projectController.createProject(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(projectResponse);
        verify(projectMemberService).addMember(new ProjectMemberRequest(projectId, actorId));
    }

    @Test
    void createProjectRejectsRequestWithoutJwtIdentity() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() -> projectController.createProject(new ProjectRequest("Project", null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("current user");
    }

    @Test
    void getAllProjectsForwardsFiltersPaginationAndScope() {
        var pageable = PageRequest.of(0, 5);
        var page = new PageImpl<>(List.of(projectResponse), pageable, 1);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getAllProjects("team", pageable, actorId, actorId, false)).thenReturn(page);

        var response = projectController.getAllProjects("team", pageable);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isSameAs(page);
        verify(projectService).getAllProjects("team", pageable, actorId, actorId, false);
    }

    @Test
    void getProjectByIdForwardsScope() {
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(projectResponse);

        var response = projectController.getProjectById(projectId);

        assertThat(response.getBody()).isEqualTo(projectResponse);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
    }

    @Test
    void replaceProjectChecksVisibilityBeforeUpdating() {
        ProjectRequest request = new ProjectRequest("Updated", "Description");
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(projectResponse);
        when(projectService.replaceProject(projectId, request, actorId)).thenReturn(projectResponse);

        var response = projectController.replaceProject(projectId, request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
        verify(projectService).replaceProject(projectId, request, actorId);
    }

    @Test
    void patchProjectChecksVisibilityBeforeUpdating() {
        ProjectPatchRequest request = new ProjectPatchRequest("Updated", null);
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(projectResponse);
        when(projectService.patchProject(projectId, request, actorId)).thenReturn(projectResponse);

        var response = projectController.patchProject(projectId, request);

        assertThat(response.getBody()).isEqualTo(projectResponse);
        verify(projectService).getProjectById(projectId, actorId, actorId, false);
        verify(projectService).patchProject(projectId, request, actorId);
    }

    @Test
    void deleteProjectChecksVisibilityAndReturnsNoContent() {
        when(userScopeService.currentUserId()).thenReturn(actorId);
        when(userScopeService.canViewAllData()).thenReturn(false);
        when(projectService.getProjectById(projectId, actorId, actorId, false)).thenReturn(projectResponse);

        var response = projectController.deleteProject(projectId);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(projectService).deleteProject(projectId);
    }
}