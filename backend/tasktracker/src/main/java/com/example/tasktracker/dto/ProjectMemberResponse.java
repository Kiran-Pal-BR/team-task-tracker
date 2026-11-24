package com.example.tasktracker.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectMemberResponse(
        UUID projectId,
        UUID userId,
        LocalDateTime joinedAt
) {}