package com.example.tasktracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record UserUpdateRequest (
  @NotBlank(message = "Username is required")
  @Size(min = 3, max = 40, message = "Username must be between 3 and 50 characters")
  String username,

  @NotBlank(message = "Email is required")
  @Email(message = "Email must be valid")
  @Size(max = 100, message = "Email must not exceed 100 characters")
  String email,

  @NotBlank(message = "Keycloak ID is required")
  @Size(max = 100, message = "Keycloak ID must not exceed 100 characters")
  String keycloakId
) {}
