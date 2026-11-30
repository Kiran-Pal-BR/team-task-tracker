package com.example.tasktracker.service;

import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.mapper.ProjectMapper;
import com.example.tasktracker.model.entity.Project;
import com.example.tasktracker.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Spy
    private ProjectMapper projectMapper = new ProjectMapper();

    @InjectMocks
    private ProjectService projectService;

    private UUID projectId;
    private UUID actorId;
    private ProjectRequest createRequest;
    private Project testProject;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        actorId = UUID.randomUUID();
        createRequest = new ProjectRequest("Test Project", "Description");
        testProject = Project.builder()
                .id(projectId)
                .name("Test Project")
                .description("Description")
                .createdBy(actorId)
                .updatedBy(actorId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Create project successfully")
    void createProject_Success() {
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectResponse response = projectService.createProject(createRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Test Project");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Get all projects with pagination")
    void getAllProjects_Success() {
        when(projectRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(org.springframework.data.domain.Page.<com.example.tasktracker.model.entity.Project>empty());

        var response = projectService.getAllProjects(null, org.springframework.data.domain.PageRequest.of(0, 5));

        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Get project by ID successfully")
    void getProjectById_Success() {
        when(projectRepository.findById(projectId)).thenReturn(java.util.Optional.of(testProject));

        ProjectResponse response = projectService.getProjectById(projectId);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(projectId);
    }

    @Test
    @DisplayName("Get project by ID throws when not found")
    void getProjectById_NotFound() {
        when(projectRepository.findById(projectId)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(projectId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Replace project successfully")
    void replaceProject_Success() {
        ProjectRequest updateRequest = new ProjectRequest("Updated", "Updated desc");
        when(projectRepository.findById(projectId)).thenReturn(java.util.Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectResponse response = projectService.replaceProject(projectId, updateRequest, actorId);

        assertThat(response).isNotNull();
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Patch project successfully")
    void patchProject_Success() {
        ProjectPatchRequest patchRequest = new ProjectPatchRequest("Patched", null);
        when(projectRepository.findById(projectId)).thenReturn(java.util.Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        ProjectResponse response = projectService.patchProject(projectId, patchRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Patched");
        assertThat(response.description()).isEqualTo("Description");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("Replace project rejects a blank name")
    void replaceProject_BlankName() {
        assertThatThrownBy(() -> projectService.replaceProject(
                projectId, new ProjectRequest(" ", "Description"), actorId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Project name");

        verifyNoInteractions(projectRepository);
    }

    @Test
    @DisplayName("Get all projects uses visibility query for scoped users")
    void getAllProjects_ScopedUser() {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 5);
        when(projectRepository.findVisibleToUser(actorId, actorId, "team", pageable))
                .thenReturn(org.springframework.data.domain.Page.empty());

        var response = projectService.getAllProjects("team", pageable, actorId, actorId, false);

        assertThat(response.getContent()).isEmpty();
        verify(projectRepository).findVisibleToUser(actorId, actorId, "team", pageable);
    }

    @Test
    @DisplayName("Get project by ID hides projects outside the user's scope")
    void getProjectById_NotVisibleToUser() {
        when(projectRepository.existsVisibleToUser(projectId, actorId, actorId)).thenReturn(false);

        assertThatThrownBy(() -> projectService.getProjectById(projectId, actorId, actorId, false))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(projectRepository, never()).findById(projectId);
    }

    @Test
    @DisplayName("Delete project successfully")
    void deleteProject_Success() {
        when(projectRepository.existsById(projectId)).thenReturn(true);

        projectService.deleteProject(projectId);

        verify(projectRepository).deleteById(projectId);
    }

    @Test
    @DisplayName("Delete project throws when not found")
    void deleteProject_NotFound() {
        when(projectRepository.existsById(projectId)).thenReturn(false);

        assertThatThrownBy(() -> projectService.deleteProject(projectId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
