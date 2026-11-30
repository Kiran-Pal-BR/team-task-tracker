package com.example.tasktracker.repository;

import com.example.tasktracker.model.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Page<Project> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("select p from Project p where (p.createdBy = :keycloakId or p.id in " +
            "(select pm.id.projectId from ProjectMember pm where pm.id.userId = :userId) or " +
            "p.id in (select t.projectId from Task t where t.assignedTo = :userId)) " +
            "and (:name is null or :name = '' or lower(p.name) like lower(concat('%', :name, '%')))" )
    Page<Project> findVisibleToUser(@Param("userId") java.util.UUID userId,
                                   @Param("keycloakId") java.util.UUID keycloakId,
                                   @Param("name") String name,
                                   Pageable pageable);

    @Query("select case when count(p) > 0 then true else false end from Project p " +
            "where p.id = :projectId and (p.createdBy = :keycloakId or p.id in " +
            "(select pm.id.projectId from ProjectMember pm where pm.id.userId = :userId) or " +
            "p.id in (select t.projectId from Task t where t.assignedTo = :userId))")
    boolean existsVisibleToUser(@Param("projectId") java.util.UUID projectId,
                                @Param("userId") java.util.UUID userId,
                                @Param("keycloakId") java.util.UUID keycloakId);

    List<Project> findByCreatedBy(UUID userId);

    List<Project> findByUpdatedBy(UUID userId);
}
