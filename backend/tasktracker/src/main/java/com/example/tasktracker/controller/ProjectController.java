package com.example.tasktracker.controller;
import com.example.tasktracker.dto.ProjectPatchRequest;
import com.example.tasktracker.dto.ProjectRequest;
import com.example.tasktracker.dto.ProjectResponse;
import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.service.ProjectMemberService;
import com.example.tasktracker.service.ProjectService;
import com.example.tasktracker.service.UserScopeService;
import com.example.tasktracker.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final ProjectMemberService projectMemberService;
    private final UserScopeService userScopeService;

    public ProjectController(ProjectService projectService, ProjectMemberService projectMemberService,
                             UserScopeService userScopeService) {
        this.projectService = projectService;
        this.projectMemberService = projectMemberService;
        this.userScopeService = userScopeService;
    }

    //Post (Create new Project)
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        ProjectResponse createdProject = projectService.createProject(request, currentUserId);
        projectMemberService.addMember(new ProjectMemberRequest(createdProject.id(), userScopeService.currentUserId()));
        return new ResponseEntity<>(createdProject, HttpStatus.CREATED);
    }

    //Get (Retrieve all projects with pagination, filtering, and sorting)
    @GetMapping
    public ResponseEntity<Page<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) String name,
            Pageable pageable) {
        Page<ProjectResponse> projects = projectService.getAllProjects(
                name, pageable, userScopeService.currentUserId(), SecurityUtil.getCurrentUserId(),
                userScopeService.canViewAllData());
        return ResponseEntity.ok(projects);
    }

    //Get(Retrieve a single project by its ID)
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable UUID id) {
        return ResponseEntity.ok(projectService.getProjectById(
                id, userScopeService.currentUserId(), SecurityUtil.getCurrentUserId(), userScopeService.canViewAllData()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable UUID id,
                                                  @Valid @RequestBody ProjectRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        projectService.getProjectById(id, userScopeService.currentUserId(), currentUserId,
                userScopeService.canViewAllData());
        ProjectResponse replacedProject = projectService.replaceProject(id, request, currentUserId);
        return ResponseEntity.ok(replacedProject);
    }

    //Patch(Partial update of an existing project)
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> patchProject(@PathVariable UUID id,
                                                @RequestBody ProjectPatchRequest request) {
        UUID currentUserId = SecurityUtil.getCurrentUserId();
        if (currentUserId == null) {
            throw new BadRequestException("Unable to determine current user from JWT token");
        }
        projectService.getProjectById(id, userScopeService.currentUserId(), currentUserId,
                userScopeService.canViewAllData());
        ProjectResponse patchedProject = projectService.patchProject(id, request, currentUserId);
        return ResponseEntity.ok(patchedProject);
    }
    //Delete Project by id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable UUID id) {
        projectService.getProjectById(id, userScopeService.currentUserId(), SecurityUtil.getCurrentUserId(),
                userScopeService.canViewAllData());
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
