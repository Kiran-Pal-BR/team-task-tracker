package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private UUID savedUserId;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("john_doe")
                .email("john@example.com")
                .keycloakId("kc-001")
                .build();
        User saved = userRepository.save(user);
        savedUserId = saved.getId();
    }

    @Test
    @DisplayName("Find by username containing ignores case")
    void findByUsernameContainingIgnoreCase() {
        Page<User> result = userRepository.findByUsernameContainingIgnoreCase("JOHN", PageRequest.of(0, 5));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("john_doe");
    }

    @Test
    @DisplayName("Find by email containing ignores case")
    void findByEmailContainingIgnoreCase() {
        Page<User> result = userRepository.findByEmailContainingIgnoreCase("EXAMPLE", PageRequest.of(0, 5));

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Find by keycloak ID")
    void findByKeycloakId() {
        Optional<User> result = userRepository.findByKeycloakId("kc-001");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("john_doe");
    }

    @Test
    @DisplayName("Pagination works")
    void pagination() {
        for (int i = 1; i <= 7; i++) {
            User user = User.builder()
                    .id(UUID.randomUUID())
                    .username("user" + i)
                    .email("user" + i + "@example.com")
                    .keycloakId("kc-" + i)
                    .build();
            userRepository.save(user);
        }

        Page<User> page = userRepository.findAll(PageRequest.of(0, 5));

        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(8);
        assertThat(page.getTotalPages()).isGreaterThanOrEqualTo(2);
    }
}
