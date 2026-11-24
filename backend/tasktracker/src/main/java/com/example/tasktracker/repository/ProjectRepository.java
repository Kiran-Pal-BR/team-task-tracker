package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Page<Project> findByNameContainingIgnoreCase(String name, Pageable pageable);

    List<Project> findByCreatedBy(UUID userId);

    List<Project> findByUpdatedBy(UUID userId);
}