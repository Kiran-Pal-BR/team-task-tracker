package com.example.tasktracker.service;

import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.repository.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserProvisioningService {
    private final UserRepository userRepository;

    public UserProvisioningService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void ensureUserExists(Jwt jwt) {
        String keycloakId = jwt.getSubject();
        if (keycloakId == null || keycloakId.isBlank()
                || userRepository.findByKeycloakId(keycloakId).isPresent()) {
            return;
        }

        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        if (username == null || username.isBlank() || email == null || email.isBlank()) {
            throw new BadRequestException("Your Keycloak account must have a username and email address");
        }
        if (userRepository.findByUsernameIgnoreCase(username).isPresent()
                || userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BadRequestException("An app user already exists with this username or email");
        }

        userRepository.insertIfKeycloakUserMissing(UUID.randomUUID(), username, email, keycloakId);
    }
}
