package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.model.entity.Project;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectMapperTest {

    private ProjectMapper projectMapper;
    private UUID actorId;

    @BeforeEach
    void setUp() {
        projectMapper = new ProjectMapper();
        actorId = UUID.randomUUID();
    }

    @Test
    void toEntityMapsRequestAndAuditFields() {
        Project project = projectMapper.toEntity(new ProjectRequest("Project", "Description"), actorId);

        assertThat(project.getName()).isEqualTo("Project");
        assertThat(project.getDescription()).isEqualTo("Description");
        assertThat(project.getCreatedBy()).isEqualTo(actorId);
        assertThat(project.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void updateEntityReplacesDetailsAndUpdatesActor() {
        Project project = Project.builder().name("Old").description("Old description").build();

        projectMapper.updateEntity(project, new ProjectRequest("New", "New description"), actorId);

        assertThat(project.getName()).isEqualTo("New");
        assertThat(project.getDescription()).isEqualTo("New description");
        assertThat(project.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void applyPatchLeavesOmittedFieldsUnchanged() {
        Project project = Project.builder().name("Existing").description("Existing description").build();

        projectMapper.applyPatch(project, new ProjectPatchRequest("Changed", null), actorId);

        assertThat(project.getName()).isEqualTo("Changed");
        assertThat(project.getDescription()).isEqualTo("Existing description");
        assertThat(project.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void toResponseCopiesEntityFields() {
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();
        Project project = Project.builder()
                .id(id).name("Project").description("Description")
                .createdBy(actorId).updatedBy(actorId).createdAt(createdAt).updatedAt(updatedAt)
                .build();

        ProjectResponse response = projectMapper.toResponse(project);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.name()).isEqualTo("Project");
        assertThat(response.description()).isEqualTo("Description");
        assertThat(response.createdBy()).isEqualTo(actorId);
        assertThat(response.updatedBy()).isEqualTo(actorId);
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.updatedAt()).isEqualTo(updatedAt);
    }
}