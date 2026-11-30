package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.Project;
import com.example.tasktracker.model.entity.ProjectMember;
import com.example.tasktracker.model.entity.ProjectMemberId;
import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AccessScopeRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectMemberRepository projectMemberRepository;
    @Autowired
    private TaskRepository taskRepository;

    @Test
    void projectVisibilityIncludesOwnerMemberAndAssigneeButExcludesOthers() {
        UUID userId = UUID.randomUUID();
        UUID keycloakId = UUID.randomUUID();
        Project ownedProject = saveProject("Owned", keycloakId);
        Project memberProject = saveProject("Member project", UUID.randomUUID());
        Project assignedProject = saveProject("Assigned project", UUID.randomUUID());
        Project hiddenProject = saveProject("Hidden project", UUID.randomUUID());

        projectMemberRepository.save(ProjectMember.builder()
                .id(new ProjectMemberId(memberProject.getId(), userId))
                .build());
        taskRepository.save(Task.builder()
                .id(UUID.randomUUID())
                .projectId(assignedProject.getId())
                .assignedTo(userId)
                .title("Assigned task")
                .status(Status.TODO)
                .priority(Priority.MEDIUM)
                .build());

        Page<Project> visible = projectRepository.findVisibleToUser(
                userId, keycloakId, null, PageRequest.of(0, 10));

        assertThat(visible.getContent()).extracting(Project::getId)
                .containsExactlyInAnyOrder(ownedProject.getId(), memberProject.getId(), assignedProject.getId())
                .doesNotContain(hiddenProject.getId());
        assertThat(projectRepository.existsVisibleToUser(ownedProject.getId(), userId, keycloakId)).isTrue();
        assertThat(projectRepository.existsVisibleToUser(hiddenProject.getId(), userId, keycloakId)).isFalse();
    }

    @Test
    void projectVisibilityAppliesOptionalNameFilter() {
        UUID userId = UUID.randomUUID();
        UUID keycloakId = UUID.randomUUID();
        Project first = saveProject("Alpha delivery", keycloakId);
        saveProject("Beta planning", keycloakId);

        Page<Project> visible = projectRepository.findVisibleToUser(
                userId, keycloakId, "ALPHA", PageRequest.of(0, 10));

        assertThat(visible.getContent()).extracting(Project::getId).containsExactly(first.getId());
    }

    @Test
    void taskVisibilityIncludesAssigneeAndCreatorAndAppliesFilters() {
        UUID userId = UUID.randomUUID();
        UUID keycloakId = UUID.randomUUID();
        Task assigned = saveTask(UUID.randomUUID(), userId, UUID.randomUUID(), "Fix login", Status.TODO, Priority.HIGH);
        Task created = saveTask(UUID.randomUUID(), UUID.randomUUID(), keycloakId, "Fix login docs", Status.TODO, Priority.HIGH);
        saveTask(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Fix other", Status.TODO, Priority.HIGH);
        saveTask(UUID.randomUUID(), userId, UUID.randomUUID(), "Fix later", Status.COMPLETED, Priority.HIGH);

        Page<Task> visible = taskRepository.findVisibleToUser(
                userId, keycloakId, null, Status.TODO, Priority.HIGH, "fix",
                PageRequest.of(0, 10));

        assertThat(visible.getContent()).extracting(Task::getId)
                .containsExactlyInAnyOrder(assigned.getId(), created.getId());
    }

    @Test
    void projectMemberRepositoryFindsMembershipsByEachCompositeKeyPart() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        ProjectMember member = projectMemberRepository.save(ProjectMember.builder()
                .id(new ProjectMemberId(projectId, userId))
                .build());

        assertThat(projectMemberRepository.findById_projectId(projectId)).containsExactly(member);
        assertThat(projectMemberRepository.findById_userId(userId)).containsExactly(member);
        assertThat(projectMemberRepository.findById_projectId(UUID.randomUUID())).isEmpty();
    }

    private Project saveProject(String name, UUID createdBy) {
        return projectRepository.save(Project.builder()
                .id(UUID.randomUUID())
                .name(name)
                .createdBy(createdBy)
                .build());
    }

    private Task saveTask(UUID id, UUID assignedTo, UUID createdBy, String title, Status status, Priority priority) {
        return taskRepository.save(Task.builder()
                .id(id)
                .projectId(UUID.randomUUID())
                .assignedTo(assignedTo)
                .createdBy(createdBy)
                .title(title)
                .status(status)
                .priority(priority)
                .build());
    }
}