package com.example.tasktracker.service;

import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.dto.ProjectMemberResponse;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.mapper.ProjectMemberMapper;
import com.example.tasktracker.model.entity.ProjectMember;
import com.example.tasktracker.model.entity.ProjectMemberId;
import com.example.tasktracker.repository.ProjectMemberRepository;
import com.example.tasktracker.repository.ProjectRepository;
import com.example.tasktracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberServiceTest {

    @Mock
    private ProjectMemberRepository projectMemberRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    @Spy
    private ProjectMemberMapper projectMemberMapper = new ProjectMemberMapper();

    @InjectMocks
    private ProjectMemberService projectMemberService;

    private UUID projectId;
    private UUID userId;
    private ProjectMemberRequest request;
    private ProjectMember testMember;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();
        request = new ProjectMemberRequest(projectId, userId);
        ProjectMemberId memberId = new ProjectMemberId(projectId, userId);
        testMember = ProjectMember.builder()
                .id(memberId)
                .joinedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Add member successfully")
    void addMember_Success() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(projectMemberRepository.save(any(ProjectMember.class))).thenReturn(testMember);

        ProjectMemberResponse response = projectMemberService.addMember(request);

        assertThat(response).isNotNull();
        verify(projectMemberRepository).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("Adding an existing membership is rejected")
    void addMember_AlreadyExists() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(projectMemberRepository.existsById(new ProjectMemberId(projectId, userId))).thenReturn(true);

        assertThatThrownBy(() -> projectMemberService.addMember(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already a member");

        verify(projectMemberRepository, never()).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("Add member fails when project not found")
    void addMember_ProjectNotFound() {
        when(projectRepository.existsById(projectId)).thenReturn(false);

        assertThatThrownBy(() -> projectMemberService.addMember(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Project not found");
    }

    @Test
    @DisplayName("Add member fails when user not found")
    void addMember_UserNotFound() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> projectMemberService.addMember(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Get members by project ID")
    void getMembersByProjectId_Success() {
        when(projectRepository.existsById(projectId)).thenReturn(true);
        when(projectMemberRepository.findById_projectId(projectId)).thenReturn(List.of(testMember));

        var response = projectMemberService.getMembersByProjectId(projectId);

        assertThat(response).hasSize(1);
    }

    @Test
    @DisplayName("Get projects by user ID")
    void getProjectsByUserId_Success() {
        when(userRepository.existsById(userId)).thenReturn(true);
        when(projectMemberRepository.findById_userId(userId)).thenReturn(List.of(testMember));

        var response = projectMemberService.getProjectsByUserId(userId);

        assertThat(response).hasSize(1);
    }

    @Test
    @DisplayName("Remove member successfully")
    void removeMember_Success() {
        when(projectMemberRepository.existsById(any(ProjectMemberId.class))).thenReturn(true);

        projectMemberService.removeMember(projectId, userId);

        verify(projectMemberRepository).deleteById(any(ProjectMemberId.class));
    }

    @Test
    @DisplayName("Remove member throws when not found")
    void removeMember_NotFound() {
        when(projectMemberRepository.existsById(any(ProjectMemberId.class))).thenReturn(false);

        assertThatThrownBy(() -> projectMemberService.removeMember(projectId, userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
