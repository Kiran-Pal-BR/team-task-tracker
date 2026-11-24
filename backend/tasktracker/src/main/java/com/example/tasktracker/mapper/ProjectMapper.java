package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.model.entity.Project;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectRequest request, UUID actorId) {
        return Project.builder()
                .name(request.name())
                .description(request.description())
                .createdBy(actorId)
                .updatedBy(actorId)
                .build();
    }

    public void updateEntity(Project project, ProjectRequest request, UUID actorId) {
        project.setName(request.name());
        project.setDescription(request.description());
        project.setUpdatedBy(actorId);
    }

    public void applyPatch(Project project, ProjectPatchRequest request, UUID actorId) {
        if (request.name() != null) {
            project.setName(request.name());
        }
        if (request.description() != null) {
            project.setDescription(request.description());
        }
        project.setUpdatedBy(actorId);
    }

    public ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedBy(),
                project.getUpdatedBy(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}