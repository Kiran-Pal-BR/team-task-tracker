package com.example.tasktracker.dto;


import jakarta.validation.constraints.Size;

public record ProjectPatchRequest(
        @Size(max = 100, message = "Project name must not exceed 100 characters")
        String name,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description
) {}
