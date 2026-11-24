package com.example.tasktracker.dto;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectResponse(
    UUID id,
    String name,
    String description,
    UUID createdBy,
    UUID updatedBy,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
)
{}
