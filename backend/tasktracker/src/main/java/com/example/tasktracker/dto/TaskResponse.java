package com.example.tasktracker.dto;

import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID projectId,
        UUID assignedTo,
        String title,
        String description,
        Status status,
        Priority priority,
        LocalDateTime dueDate,
        UUID createdBy,
        UUID updatedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}