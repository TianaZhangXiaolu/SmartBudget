package com.smartbudget.dto.projectmember;

import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;

import java.time.OffsetDateTime;

public record ProjectMemberResponse(
        Long id,
        Long userId,
        String username,
        String email,
        ProjectRole role,
        OffsetDateTime joinedAt
) {
    public static ProjectMemberResponse from(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getUsername(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}