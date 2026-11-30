package com.example.tasktracker.service;

import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class UserScopeService {
    private static final Set<String> GLOBAL_VIEW_ROLES = Set.of(
            "ROLE_ADMIN", "ROLE_TL", "ROLE_TEAM_LEAD", "ROLE_TEAMLEAD"
    );

    private final UserRepository userRepository;

    public UserScopeService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UUID currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new ResourceNotFoundException("Current app user could not be found");
        }
        return userRepository.findByKeycloakId(jwt.getSubject())
                .map(user -> user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Current app user could not be found"));
    }

    public boolean canViewAllData() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> GLOBAL_VIEW_ROLES.contains(authority.getAuthority().toUpperCase()));
    }
}
