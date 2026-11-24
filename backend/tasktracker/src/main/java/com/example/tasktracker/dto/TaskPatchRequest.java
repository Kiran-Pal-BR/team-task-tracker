package com.example.tasktracker.dto;

import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskPatchRequest(
        UUID projectId,
        UUID assignedTo,

        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        Status status,
        Priority priority,
        LocalDateTime dueDate
) {}