package com.example.tasktracker.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ProjectMemberRequest(
        @NotNull(message = "Project ID is required")
        UUID projectId,

        @NotNull(message = "User ID is required")
        UUID userId
) {}