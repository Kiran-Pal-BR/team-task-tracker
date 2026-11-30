package com.example.tasktracker.service;

import com.example.tasktracker.dto.UserCreateRequest;
import com.example.tasktracker.dto.UserPatchRequest;
import com.example.tasktracker.dto.UserResponse;
import com.example.tasktracker.dto.UserUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.mapper.UserMapper;
import com.example.tasktracker.model.entity.User;
import com.example.tasktracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    //Create a new User
    @Transactional
    public UserResponse createUser(UserCreateRequest request, UUID currentUserId) {
        if (request == null) {
            throw new BadRequestException("User payload cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        User user = userMapper.toEntity(request, currentUserId);
        if (user.getId() == null) {
            user.setId(UUID.randomUUID());
        }

        validateUniqueFields(user, null);

        return userMapper.toResponse(userRepository.save(user));
    }

    //Retrieve all users with pagination, filtering, and sorting
    public Page<UserResponse> getAllUsers(String username, String email, Pageable pageable) {
        Page<User> users;

        if (username != null && !username.isBlank()) {
            if (email != null && !email.isBlank()) {
                users = userRepository.findByUsernameContainingIgnoreCaseAndEmailContainingIgnoreCase(
                    username, email, pageable);
            } else {
                users = userRepository.findByUsernameContainingIgnoreCase(username, pageable);
            }
        } else if (email != null && !email.isBlank()) {
            users = userRepository.findByEmailContainingIgnoreCase(email, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }

        return users.map(userMapper::toResponse);
    }

    //Retrieve a single user by UUID
    public UserResponse getUserById(UUID id) {
        if (id == null) {
            throw new BadRequestException("User id cannot be null");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toResponse(user);
    }

    //Retrieve a user by email
    public UserResponse getUserByEmailIgnoreCase(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email cannot be blank");
        }
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return userMapper.toResponse(user);
    }

    //Retrieve User by keycloak ID
    public UserResponse getUserByKeycloakId(String keycloakId) {
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new BadRequestException("Keycloak ID cannot be blank");
        }
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with keycloak ID: " + keycloakId));
        return userMapper.toResponse(user);
    }

    //PUT: Full replacement of user details
    @Transactional
    public UserResponse replaceUser(UUID id, UserUpdateRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("User ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated user details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        validateUniqueFieldsForUpdatePut(existingUser, request, id);

        userMapper.updateEntity(existingUser, request, currentUserId);
        return userMapper.toResponse(userRepository.save(existingUser));
    }

    //Patch: Partial Update user details.
    @Transactional
    public UserResponse patchUser(UUID id, UserPatchRequest request, UUID currentUserId) {
        if (id == null) {
            throw new BadRequestException("User ID cannot be null");
        }
        if (request == null) {
            throw new BadRequestException("Updated user details cannot be null");
        }
        if (currentUserId == null) {
            throw new BadRequestException("Current user ID cannot be null");
        }

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        validateUniqueFieldsForUpdatePatch(existingUser, request, id);

        userMapper.applyPatch(existingUser, request, currentUserId);
        return userMapper.toResponse(userRepository.save(existingUser));
    }

    //Delete user by UUID
    @Transactional
    public void deleteUser(UUID id) {
        if (id == null) {
            throw new BadRequestException("User Id cannot be null for deletion");
        }
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private void validateUniqueFields(User candidate, UUID excludeId) {
        if (candidate.getUsername() != null && !candidate.getUsername().isBlank()) {
            userRepository.findByUsernameIgnoreCase(candidate.getUsername())
                    .filter(existing -> excludeId == null || !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Username already exists: " + candidate.getUsername());
                    });
        }
        if (candidate.getEmail() != null && !candidate.getEmail().isBlank()) {
            userRepository.findByEmailIgnoreCase(candidate.getEmail())
                    .filter(existing -> excludeId == null || !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Email already exists: " + candidate.getEmail());
                    });
        }
        if (candidate.getKeycloakId() != null && !candidate.getKeycloakId().isBlank()) {
            userRepository.findByKeycloakId(candidate.getKeycloakId())
                    .filter(existing -> excludeId == null || !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Keycloak ID already exists: " + candidate.getKeycloakId());
                    });
        }
    }

    private void validateUniqueFieldsForUpdatePut(User existingUser, UserUpdateRequest request, UUID excludeId) {
        if (request.username() != null && !request.username().equals(existingUser.getUsername())) {
            userRepository.findByUsernameIgnoreCase(request.username())
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Username already exists: " + request.username());
                    });
        }
        if (request.email() != null && !request.email().equals(existingUser.getEmail())) {
            userRepository.findByEmailIgnoreCase(request.email())
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Email already exists: " + request.email());
                    });
        }
        if (request.keycloakId() != null && !request.keycloakId().equals(existingUser.getKeycloakId())) {
            userRepository.findByKeycloakId(request.keycloakId())
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Keycloak ID already exists: " + request.keycloakId());
                    });
        }
    }

    private void validateUniqueFieldsForUpdatePatch(User existingUser, UserPatchRequest request, UUID excludeId) {
        String username = request.username() != null && !request.username().isBlank() ? request.username() : existingUser.getUsername();
        String email = request.email() != null && !request.email().isBlank() ? request.email() : existingUser.getEmail();
        String keycloakId = request.keycloakId() != null && !request.keycloakId().isBlank() ? request.keycloakId() : existingUser.getKeycloakId();

        if (username != null && !username.equals(existingUser.getUsername())) {
            userRepository.findByUsernameIgnoreCase(username)
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Username already exists: " + username);
                    });
        }
        if (email != null && !email.equals(existingUser.getEmail())) {
            userRepository.findByEmailIgnoreCase(email)
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Email already exists: " + email);
                    });
        }
        if (keycloakId != null && !keycloakId.equals(existingUser.getKeycloakId())) {
            userRepository.findByKeycloakId(keycloakId)
                    .filter(existing -> !existing.getId().equals(excludeId))
                    .ifPresent(existing -> {
                        throw new BadRequestException("Keycloak ID already exists: " + keycloakId);
                    });
        }
    }

}
