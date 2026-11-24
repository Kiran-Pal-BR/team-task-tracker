package com.example.tasktracker.mapper;
import com.example.tasktracker.dto.UserCreateRequest;
import com.example.tasktracker.dto.UserPatchRequest;
import com.example.tasktracker.dto.UserResponse;
import com.example.tasktracker.dto.UserUpdateRequest;
import com.example.tasktracker.model.entity.User;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserMapper {
    public User toEntity(UserCreateRequest request, UUID actorId) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .keycloakId(request.keycloakId())
                .createdBy(actorId)
                .updatedBy(actorId)
                .build();
    }
    public void updateEntity(User user, UserUpdateRequest request, UUID actorId) {
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setKeycloakId(request.keycloakId());
        user.setUpdatedBy(actorId);
    }
    public void applyPatch(User user, UserPatchRequest request, UUID actorId) {
        if (request.username() != null) {
            user.setUsername(request.username());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.keycloakId() != null) {
            user.setKeycloakId(request.keycloakId());
        }
        user.setUpdatedBy(actorId);
    }
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getKeycloakId(),
                user.getCreatedBy(),
                user.getUpdatedBy(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
