package com.smartbudget.dto.invitation;

import com.smartbudget.projectinvitation.InvitationStatus;

import java.time.OffsetDateTime;

public record InvitationListResponse(
        Long id,
        Long projectId,
        String projectName,
        String currency,
        String invitedEmail,
        String invitedByUsername,
        InvitationStatus status,
        OffsetDateTime expiresAt,
        OffsetDateTime createdAt
) {}