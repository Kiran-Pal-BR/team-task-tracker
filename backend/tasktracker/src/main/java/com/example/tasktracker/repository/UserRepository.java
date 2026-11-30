package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByKeycloakId(String keycloakId);

    @Modifying
    @Query(value = "INSERT INTO users (id, username, email, keycloak_id) " +
            "VALUES (:id, :username, :email, :keycloakId) " +
            "ON CONFLICT (keycloak_id) DO NOTHING", nativeQuery = true)
    int insertIfKeycloakUserMissing(@Param("id") UUID id,
                                    @Param("username") String username,
                                    @Param("email") String email,
                                    @Param("keycloakId") String keycloakId);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByUsernameIgnoreCase(String username);

    Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    Page<User> findByUsernameContainingIgnoreCaseAndEmailContainingIgnoreCase(
            String username, String email, Pageable pageable);
}
