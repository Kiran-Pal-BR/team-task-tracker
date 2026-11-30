package com.example.tasktracker.service;

import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.entity.User;
import com.example.tasktracker.repository.UserRepository;
import com.example.tasktracker.support.SecurityTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserScopeServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserScopeService userScopeService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void currentUserIdResolvesJwtSubjectToLocalUserId() {
        UUID localUserId = UUID.randomUUID();
        SecurityTestSupport.authenticateAs(UUID.randomUUID());
        String subject = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getSubject();
        when(userRepository.findByKeycloakId(subject)).thenReturn(Optional.of(User.builder().id(localUserId).build()));

        assertThat(userScopeService.currentUserId()).isEqualTo(localUserId);
    }

    @Test
    void currentUserIdRejectsMissingAuthentication() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(userScopeService::currentUserId)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Current app user could not be found");
    }

    @Test
    void currentUserIdRejectsJwtWithoutLocalUser() {
        SecurityTestSupport.authenticateAs(UUID.randomUUID());
        String subject = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getSubject();
        when(userRepository.findByKeycloakId(subject)).thenReturn(Optional.empty());

        assertThatThrownBy(userScopeService::currentUserId)
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void canViewAllDataRecognizesConfiguredRoleCaseInsensitively() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").subject("subject").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(
                jwt, List.of(new SimpleGrantedAuthority("ROLE_team_lead"))));

        assertThat(userScopeService.canViewAllData()).isTrue();
    }

    @Test
    void canViewAllDataIsFalseWithoutGlobalRoleOrAuthentication() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").subject("subject").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(
                jwt, List.of(new SimpleGrantedAuthority("ROLE_USER"))));
        assertThat(userScopeService.canViewAllData()).isFalse();

        SecurityContextHolder.clearContext();
        assertThat(userScopeService.canViewAllData()).isFalse();
    }
}