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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserService userService;

    private UUID userId;
    private UUID actorId;
    private UserCreateRequest createRequest;
    private User testUser;
    private UserResponse testUserResponse;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        actorId = UUID.randomUUID();
        createRequest = new UserCreateRequest("john_doe", "john@example.com", "kc-001");
        testUser = User.builder()
                .id(userId)
                .username("john_doe")
                .email("john@example.com")
                .keycloakId("kc-001")
                .createdBy(actorId)
                .updatedBy(actorId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        testUserResponse = userMapper.toResponse(testUser);
    }

    @Test
    @DisplayName("Create user successfully")
    void createUser_Success() {
        when(userRepository.findByUsernameIgnoreCase("john_doe")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByKeycloakId("kc-001")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.createUser(createRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo("john_doe");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Create user fails when username exists")
    void createUser_UsernameExists() {
        when(userRepository.findByUsernameIgnoreCase("john_doe")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.createUser(createRequest, actorId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username already exists");
    }

    @Test
    @DisplayName("Create user fails when email exists")
    void createUser_EmailExists() {
        when(userRepository.findByUsernameIgnoreCase("john_doe")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("john@example.com")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.createUser(createRequest, actorId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email already exists");
    }

    @Test
    @DisplayName("Create user fails when Keycloak ID exists")
    void createUser_KeycloakIdExists() {
        when(userRepository.findByUsernameIgnoreCase("john_doe")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByKeycloakId("kc-001")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.createUser(createRequest, actorId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Keycloak ID already exists");
    }

    @Test
    @DisplayName("Get all users with pagination")
    void getAllUsers_Success() {
        when(userRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(org.springframework.data.domain.Page.<com.example.tasktracker.model.entity.User>empty());

        var response = userService.getAllUsers(null, null, org.springframework.data.domain.PageRequest.of(0, 5));

        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Get user by ID successfully")
    void getUserById_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getUserById(userId);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Get user by ID throws when not found")
    void getUserById_NotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Get user by ID throws when null")
    void getUserById_NullId() {
        assertThatThrownBy(() -> userService.getUserById(null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("User id cannot be null");
    }

    @Test
    @DisplayName("Replace user successfully")
    void replaceUser_Success() {
        UserUpdateRequest updateRequest = new UserUpdateRequest("john_updated", "john_updated@example.com", "kc-002");
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.replaceUser(userId, updateRequest, actorId);

        assertThat(response).isNotNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Patch user successfully")
    void patchUser_Success() {
        UserPatchRequest patchRequest = new UserPatchRequest("john_patched", null, null);
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.patchUser(userId, patchRequest, actorId);

        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo("john_patched");
        assertThat(response.email()).isEqualTo("john@example.com");
        assertThat(response.keycloakId()).isEqualTo("kc-001");
        verify(userRepository).save(any(User.class));
    }


    @Test
    @DisplayName("Delete user successfully")
    void deleteUser_Success() {
        when(userRepository.existsById(userId)).thenReturn(true);
        doNothing().when(userRepository).deleteById(userId);

        userService.deleteUser(userId);

        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Delete user throws when not found")
    void deleteUser_NotFound() {
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }
}
