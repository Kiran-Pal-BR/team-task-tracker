package com.example.tasktracker.dto;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
public record TaskCreateRequest(
        @NotNull(message = "Project ID is required")
        UUID projectId,
        UUID assignedTo,

        @NotBlank(message = "Task title is required")
        @Size(max = 100, message = "Title must not exceed 100 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        Status status,
        Priority priority,

        LocalDateTime dueDate
) {}
