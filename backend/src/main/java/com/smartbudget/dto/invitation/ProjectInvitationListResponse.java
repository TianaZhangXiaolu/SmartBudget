package com.smartbudget.dto.invitation;

import com.smartbudget.projectinvitation.InvitationStatus;

import java.time.OffsetDateTime;

public record ProjectInvitationListResponse(
        Long invitationId,
        Long projectId,
        String projectName,
        String invitedEmail,
        String invitedByUsername,
        InvitationStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {}