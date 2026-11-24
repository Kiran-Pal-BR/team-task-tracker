package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    Page<Task> findByProjectId(UUID projectId, Pageable pageable);

    Page<Task> findByAssignedTo(UUID assignedTo, Pageable pageable);

    Page<Task> findByProjectIdAndStatus(UUID projectId, Status status, Pageable pageable);

    Page<Task> findByProjectIdAndPriority(UUID projectId, Priority priority, Pageable pageable);

    Page<Task> findByStatus(Status status, Pageable pageable);

    Page<Task> findByPriority(Priority priority, Pageable pageable);

    Page<Task> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
