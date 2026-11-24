package com.example.tasktracker.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record UserPatchRequest(

        @Size(min = 3, max = 40, message = "Username must be between 3 and 40 characters")
        String username,


        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,


        @Size(max = 100, message = "Keycloak ID must not exceed 100 characters")
        String keycloakId
){}
