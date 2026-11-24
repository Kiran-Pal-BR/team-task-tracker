package com.example.tasktracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record UserCreateRequest (
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 40, message = "Username must be between 3 and 50 characters")
    String username,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message="Email must not exceeds 100 character")
    String email,

    @NotBlank(message = "Keycloak ID is required")
    @Size(max = 100 , message = "Keycloak id must not exceeds 100 characters")
    String keycloakId

){}

