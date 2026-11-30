package com.example.tasktracker.service;

import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.mapper.ProjectMapper;
import com.example.tasktracker.model.entity.Project;
import com.example.tasktracker.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;


    public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
    }

    //Create new project
    @Transactional
    public ProjectResponse createProject(ProjectRequest request, UUID currentUserId) {
        if (request == null) {
            throw new BadRequestException("Project payload cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        Project project = projectMapper.toEntity(request, currentUserId);
        if (project.getId() == null) {
            project.setId(UUID.randomUUID());
        }

        return projectMapper.toResponse(projectRepository.save(project));
    }


    // PUT: Full replacement of an existing project.

    @Transactional
    public ProjectResponse replaceProject(UUID id, ProjectRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("Project ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated project details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }
        if (request.name() == null || request.name().isBlank()) {
            throw new BadRequestException("Project name cannot be null or blank");
        }

        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        projectMapper.updateEntity(existingProject, request, currentUserId);
        return projectMapper.toResponse(projectRepository.save(existingProject));
    }


     //PATCH: Partial update of an existing project.

    @Transactional
    public ProjectResponse patchProject(UUID id, ProjectPatchRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("Project ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated project details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        if (request.name() != null && request.name().isBlank()) {
            throw new BadRequestException("Project name cannot be blank");
        }
        projectMapper.applyPatch(existingProject, request, currentUserId);
        return projectMapper.toResponse(projectRepository.save(existingProject));
    }


     //Retrieve all projects with pagination, filtering, and sorting.

    public Page<ProjectResponse> getAllProjects(String name, Pageable pageable) {
        Page<Project> projects;

        if (name != null && !name.isBlank()) {
            projects = projectRepository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            projects = projectRepository.findAll(pageable);
        }

        return projects.map(projectMapper::toResponse);
    }

    public Page<ProjectResponse> getAllProjects(String name, Pageable pageable,
                                                UUID userId, UUID keycloakId, boolean canViewAll) {
        if (canViewAll) {
            return getAllProjects(name, pageable);
        }
        return projectRepository.findVisibleToUser(userId, keycloakId, name, pageable)
                .map(projectMapper::toResponse);
    }


     // Retrieve a project by ID.

    public ProjectResponse getProjectById(UUID id) {
        if (id == null) {
            throw new BadRequestException("Project ID cannot be null");
        }
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return projectMapper.toResponse(project);
    }

    public ProjectResponse getProjectById(UUID id, UUID userId, UUID keycloakId, boolean canViewAll) {
        if (!canViewAll && !projectRepository.existsVisibleToUser(id, userId, keycloakId)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        return getProjectById(id);
    }


     //Delete a project by ID.

    @Transactional
    public void deleteProject(UUID id) {
        if (id == null) {
            throw new BadRequestException("Project ID cannot be null for deletion");
        }
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }
}
