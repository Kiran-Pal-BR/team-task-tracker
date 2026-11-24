package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.TaskCreateRequest;
import com.example.tasktracker.dto.TaskPatchRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.dto.TaskUpdateRequest;
import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TaskMapper {

    public Task toEntity(TaskCreateRequest request, UUID actorId) {
        return Task.builder()
                .projectId(request.projectId())
                .assignedTo(request.assignedTo())
                .title(request.title())
                .description(request.description())
                .status(request.status() != null ? request.status() : Status.TODO)
                .priority(request.priority() != null ? request.priority() : Priority.MEDIUM)
                .dueDate(request.dueDate())
                .createdBy(actorId)
                .updatedBy(actorId)
                .build();
    }

    public void updateEntity(Task task, TaskUpdateRequest request, UUID actorId) {
        task.setProjectId(request.projectId());
        task.setAssignedTo(request.assignedTo());
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setUpdatedBy(actorId);
    }

    public void applyPatch(Task task, TaskPatchRequest request, UUID actorId) {
        if (request.projectId() != null) {
            task.setProjectId(request.projectId());
        }
        if (request.assignedTo() != null) {
            task.setAssignedTo(request.assignedTo());
        }
        if (request.title() != null) {
            task.setTitle(request.title());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        task.setUpdatedBy(actorId);
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getProjectId(),
                task.getAssignedTo(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedBy(),
                task.getUpdatedBy(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}