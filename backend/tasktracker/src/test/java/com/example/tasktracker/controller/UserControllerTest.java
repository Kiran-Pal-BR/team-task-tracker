package com.example.tasktracker.controller;

import com.example.tasktracker.dto.UserCreateRequest;
import com.example.tasktracker.dto.UserPatchRequest;
import com.example.tasktracker.dto.UserResponse;
import com.example.tasktracker.dto.UserUpdateRequest;
import com.example.tasktracker.exception.BadRequestException;
import com.example.tasktracker.service.UserService;
import com.example.tasktracker.support.SecurityTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private UUID actorId;
    private UUID userId;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        userId = UUID.randomUUID();
        userResponse = new UserResponse(userId, "user", "user@example.com", "kc-user", actorId, actorId, null, null);
        SecurityTestSupport.authenticateAs(actorId);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createUserReturnsCreated() {
        UserCreateRequest request = new UserCreateRequest("user", "user@example.com", "kc-user");
        when(userService.createUser(request, actorId)).thenReturn(userResponse);

        var response = userController.createUser(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(userResponse);
    }

    @Test
    void createUserRejectsRequestWithoutJwtIdentity() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() -> userController.createUser(
                new UserCreateRequest("user", "user@example.com", "kc-user")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("current user");
    }

    @Test
    void getAllUsersForwardsFiltersAndPagination() {
        var pageable = PageRequest.of(0, 5);
        var page = new PageImpl<>(List.of(userResponse), pageable, 1);
        when(userService.getAllUsers("user", "example", pageable)).thenReturn(page);

        var response = userController.getAllUsers("user", "example", pageable);

        assertThat(response.getBody()).isSameAs(page);
        verify(userService).getAllUsers("user", "example", pageable);
    }

    @Test
    void getUserByIdDelegatesToService() {
        when(userService.getUserById(userId)).thenReturn(userResponse);

        var response = userController.getUserById(userId);

        assertThat(response.getBody()).isEqualTo(userResponse);
    }

    @Test
    void replaceUserUsesAuthenticatedActorAndReturnsUpdatedResponse() {
        UserUpdateRequest request = new UserUpdateRequest("updated", "updated@example.com", "kc-updated");
        when(userService.replaceUser(userId, request, actorId)).thenReturn(userResponse);

        var response = userController.replaceUser(userId, request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        verify(userService).replaceUser(userId, request, actorId);
    }

    @Test
    void patchUserUsesAuthenticatedActorAndReturnsUpdatedResponse() {
        UserPatchRequest request = new UserPatchRequest("updated", null, null);
        when(userService.patchUser(userId, request, actorId)).thenReturn(userResponse);

        var response = userController.patchUser(userId, request);

        assertThat(response.getBody()).isEqualTo(userResponse);
        verify(userService).patchUser(userId, request, actorId);
    }

    @Test
    void deleteUserReturnsNoContent() {
        var response = userController.deleteUser(userId);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(userService).deleteUser(userId);
    }
}