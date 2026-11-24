package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.UserCreateRequest;
import com.example.tasktracker.dto.UserPatchRequest;
import com.example.tasktracker.dto.UserResponse;
import com.example.tasktracker.dto.UserUpdateRequest;
import com.example.tasktracker.model.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private UserMapper userMapper;
    private UUID actorId;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
        actorId = UUID.randomUUID();
    }

    @Test
    @DisplayName("toEntity maps DTO to User entity")
    void toEntity_Success() {
        UserCreateRequest request = new UserCreateRequest("john", "john@example.com", "kc-001");

        User user = userMapper.toEntity(request, actorId);

        assertThat(user.getUsername()).isEqualTo("john");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getKeycloakId()).isEqualTo("kc-001");
        assertThat(user.getCreatedBy()).isEqualTo(actorId);
        assertThat(user.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    @DisplayName("updateEntity replaces all fields")
    void updateEntity_Success() {
        User user = User.builder().id(UUID.randomUUID()).username("old").email("old@example.com").keycloakId("kc-old").build();
        UserUpdateRequest request = new UserUpdateRequest("new", "new@example.com", "kc-new");

        userMapper.updateEntity(user, request, actorId);

        assertThat(user.getUsername()).isEqualTo("new");
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        assertThat(user.getKeycloakId()).isEqualTo("kc-new");
        assertThat(user.getUpdatedBy()).isEqualTo(actorId);
    }

    @Test
    @DisplayName("applyPatch updates only non-null fields")
    void applyPatch_Success() {
        User user = User.builder().id(UUID.randomUUID()).username("john").email("john@example.com").keycloakId("kc-001").build();
        UserPatchRequest request = new UserPatchRequest("jane", null, null);

        userMapper.applyPatch(user, request, actorId);

        assertThat(user.getUsername()).isEqualTo("jane");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getKeycloakId()).isEqualTo("kc-001");
    }

    @Test
    @DisplayName("toResponse maps User entity to DTO")
    void toResponse_Success() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .username("john")
                .email("john@example.com")
                .keycloakId("kc-001")
                .createdBy(actorId)
                .updatedBy(actorId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserResponse response = userMapper.toResponse(user);

        assertThat(response.id()).isEqualTo(userId);
        assertThat(response.username()).isEqualTo("john");
        assertThat(response.email()).isEqualTo("john@example.com");
    }
}
