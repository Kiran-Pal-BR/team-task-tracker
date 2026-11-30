package com.example.tasktracker.controller;

import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.dto.ProjectMemberResponse;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.service.ProjectMemberService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectMemberControllerTest {

    @Mock
    private ProjectMemberService projectMemberService;

    @InjectMocks
    private ProjectMemberController projectMemberController;

    @Test
    void addMemberReturnsCreated() {
        ProjectMemberRequest request = new ProjectMemberRequest(UUID.randomUUID(), UUID.randomUUID());
        ProjectMemberResponse member = new ProjectMemberResponse(request.projectId(), request.userId(), null);
        when(projectMemberService.addMember(request)).thenReturn(member);

        var response = projectMemberController.addMember(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(member);
    }

    @Test
    void getMembershipsByProjectIdDelegatesToProjectLookup() {
        UUID projectId = UUID.randomUUID();
        List<ProjectMemberResponse> memberships = List.of(new ProjectMemberResponse(projectId, UUID.randomUUID(), null));
        when(projectMemberService.getMembersByProjectId(projectId)).thenReturn(memberships);

        var response = projectMemberController.getMemberships(projectId, null);

        assertThat(response.getBody()).isSameAs(memberships);
        verify(projectMemberService).getMembersByProjectId(projectId);
    }

    @Test
    void getMembershipsByUserIdDelegatesToUserLookup() {
        UUID userId = UUID.randomUUID();
        List<ProjectMemberResponse> memberships = List.of(new ProjectMemberResponse(UUID.randomUUID(), userId, null));
        when(projectMemberService.getProjectsByUserId(userId)).thenReturn(memberships);

        var response = projectMemberController.getMemberships(null, userId);

        assertThat(response.getBody()).isSameAs(memberships);
        verify(projectMemberService).getProjectsByUserId(userId);
    }

    @Test
    void getMembershipsRequiresAtLeastOneFilter() {
        assertThatThrownBy(() -> projectMemberController.getMemberships(null, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Either");
    }

    @Test
    void removeMemberReturnsNoContent() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        var response = projectMemberController.removeMember(projectId, userId);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(projectMemberService).removeMember(projectId, userId);
    }
}