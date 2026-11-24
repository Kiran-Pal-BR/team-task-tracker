package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.dto.ProjectMemberResponse;
import com.example.tasktracker.model.entity.ProjectMember;
import com.example.tasktracker.model.entity.ProjectMemberId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProjectMemberMapper {

    public ProjectMember toEntity(ProjectMemberRequest request) {
        ProjectMemberId id = new ProjectMemberId(request.projectId(), request.userId());
        return ProjectMember.builder()
                .id(id)
                .build();
    }

    public ProjectMemberResponse toResponse(ProjectMember member) {
        UUID projectId = member.getId() != null ? member.getId().getProjectId() : null;
        UUID userId = member.getId() != null ? member.getId().getUserId() : null;
        return new ProjectMemberResponse(
                projectId,
                userId,
                member.getJoinedAt()
        );
    }
}