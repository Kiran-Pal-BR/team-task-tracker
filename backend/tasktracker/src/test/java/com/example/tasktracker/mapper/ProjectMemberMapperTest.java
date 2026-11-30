package com.example.tasktracker.mapper;

import com.example.tasktracker.dto.ProjectMemberRequest;
import com.example.tasktracker.dto.ProjectMemberResponse;
import com.example.tasktracker.model.entity.ProjectMember;
import com.example.tasktracker.model.entity.ProjectMemberId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectMemberMapperTest {

    private final ProjectMemberMapper projectMemberMapper = new ProjectMemberMapper();

    @Test
    void toEntityBuildsCompositeId() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ProjectMember member = projectMemberMapper.toEntity(new ProjectMemberRequest(projectId, userId));

        assertThat(member.getId()).isEqualTo(new ProjectMemberId(projectId, userId));
        assertThat(member.getJoinedAt()).isNull();
    }

    @Test
    void toResponseMapsMembershipFields() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDateTime joinedAt = LocalDateTime.now();
        ProjectMember member = ProjectMember.builder()
                .id(new ProjectMemberId(projectId, userId))
                .joinedAt(joinedAt)
                .build();

        ProjectMemberResponse response = projectMemberMapper.toResponse(member);

        assertThat(response.projectId()).isEqualTo(projectId);
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.joinedAt()).isEqualTo(joinedAt);
    }

    @Test
    void toResponseHandlesMissingCompositeId() {
        ProjectMemberResponse response = projectMemberMapper.toResponse(new ProjectMember());

        assertThat(response.projectId()).isNull();
        assertThat(response.userId()).isNull();
        assertThat(response.joinedAt()).isNull();
    }
}