package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.Task;
import com.example.tasktracker.model.enums.Priority;
import com.example.tasktracker.model.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("select t from Task t where (t.assignedTo = :userId or t.createdBy = :keycloakId) " +
            "and (:projectId is null or t.projectId = :projectId) " +
            "and (:status is null or t.status = :status) " +
            "and (:priority is null or t.priority = :priority) " +
            "and (:title is null or :title = '' or lower(t.title) like lower(concat('%', :title, '%')))" )
    Page<Task> findVisibleToUser(@Param("userId") UUID userId,
                                @Param("keycloakId") UUID keycloakId,
                                @Param("projectId") UUID projectId,
                                @Param("status") Status status,
                                @Param("priority") Priority priority,
                                @Param("title") String title,
                                Pageable pageable);

    @Query("select t from Task t where (:canViewAll = true or t.assignedTo = :userId or t.createdBy = :keycloakId) " +
            "and (:projectId is null or t.projectId = :projectId) " +
            "and (:assignedTo is null or t.assignedTo = :assignedTo) " +
            "and (:status is null or t.status = :status) " +
            "and (:priority is null or t.priority = :priority) " +
            "and (:title is null or :title = '' or lower(t.title) like lower(concat('%', :title, '%')))" )
    Page<Task> findMatchingTasks(@Param("canViewAll") boolean canViewAll,
                                 @Param("userId") UUID userId,
                                 @Param("keycloakId") UUID keycloakId,
                                 @Param("projectId") UUID projectId,
                                 @Param("assignedTo") UUID assignedTo,
                                 @Param("status") Status status,
                                 @Param("priority") Priority priority,
                                 @Param("title") String title,
                                 Pageable pageable);
}
