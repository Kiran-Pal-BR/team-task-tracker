package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.TaskCreateRequest;
import com.example.tasktracker.dto.TaskPatchRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.dto.TaskUpdateRequest;
import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMapperTest {

    private TaskMapper taskMapper;
    private UUID projectId;
    private UUID actorId;

    @BeforeEach
    void setUp() {
        taskMapper = new TaskMapper();
        projectId = UUID.randomUUID();
        actorId = UUID.randomUUID();
    }

    @Test
    void toEntityUsesDefaultsWhenStatusAndPriorityAreOmitted() {
        Task task = taskMapper.toEntity(
                new TaskCreateRequest(projectId, null, "Task", null, null, null, null), actorId);

        assertThat(task.getProjectId()).isEqualTo(projectId);
        assertThat(task.getTitle()).isEqualTo("Task");
        assertThat(task.getStatus()).isEqualTo(Status.TODO);
        assertThat(task.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(task.getCreatedBy()).isEqualTo(actorId);
        assertThat(task.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void toEntityPreservesExplicitStatusAndPriority() {
        Task task = taskMapper.toEntity(
                new TaskCreateRequest(projectId, null, "Task", null, Status.COMPLETED, Priority.URGENT, null), actorId);

        assertThat(task.getStatus()).isEqualTo(Status.COMPLETED);
        assertThat(task.getPriority()).isEqualTo(Priority.URGENT);
    }

    @Test
    void updateEntityReplacesValuesAndUpdatesActor() {
        Task task = Task.builder().projectId(projectId).title("Old").status(Status.TODO).priority(Priority.LOW).build();
        UUID targetProjectId = UUID.randomUUID();
        TaskUpdateRequest request = new TaskUpdateRequest(
                targetProjectId, null, "New", "Description", Status.IN_PROGRESS, Priority.HIGH, null);

        taskMapper.updateEntity(task, request, actorId);

        assertThat(task.getProjectId()).isEqualTo(targetProjectId);
        assertThat(task.getTitle()).isEqualTo("New");
        assertThat(task.getDescription()).isEqualTo("Description");
        assertThat(task.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(task.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(task.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void applyPatchLeavesOmittedValuesUnchanged() {
        Task task = Task.builder()
                .projectId(projectId).title("Existing").description("Existing description")
                .status(Status.TODO).priority(Priority.MEDIUM)
                .build();

        taskMapper.applyPatch(task,
                new TaskPatchRequest(null, null, "Changed", null, Status.COMPLETED, null, null), actorId);

        assertThat(task.getProjectId()).isEqualTo(projectId);
        assertThat(task.getTitle()).isEqualTo("Changed");
        assertThat(task.getDescription()).isEqualTo("Existing description");
        assertThat(task.getStatus()).isEqualTo(Status.COMPLETED);
        assertThat(task.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(task.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    void toResponseCopiesTaskFields() {
        UUID taskId = UUID.randomUUID();
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        Task task = Task.builder().id(taskId).projectId(projectId).title("Task")
                .status(Status.IN_PROGRESS).priority(Priority.HIGH).dueDate(dueDate)
                .createdBy(actorId).updatedBy(actorId).createdAt(createdAt)
                .build();

        TaskResponse response = taskMapper.toResponse(task);

        assertThat(response.id()).isEqualTo(taskId);
        assertThat(response.projectId()).isEqualTo(projectId);
        assertThat(response.title()).isEqualTo("Task");
        assertThat(response.status()).isEqualTo(Status.IN_PROGRESS);
        assertThat(response.priority()).isEqualTo(Priority.HIGH);
        assertThat(response.dueDate()).isEqualTo(dueDate);
        assertThat(response.createdBy()).isEqualTo(actorId);
        assertThat(response.createdAt()).isEqualTo(createdAt);
    }
}