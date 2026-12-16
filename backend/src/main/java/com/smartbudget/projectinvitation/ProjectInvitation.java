
package com.smartbudget.projectinvitation;

import com.smartbudget.project.Project;
import com.smartbudget.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "project_invitations")
public class ProjectInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "invited_email", nullable = false, length = 255)
    private String invitedEmail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_by_user_id", nullable = false)
    private User invitedBy;

    @Column(name = "token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvitationStatus status;

    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected ProjectInvitation() {
    }
    public ProjectInvitation(
            Project project,
            String invitedEmail,
            User invitedBy,
            String tokenHash,
            InvitationStatus status,
            OffsetDateTime expiresAt
    ) {
        this.project = project;
        this.invitedEmail = invitedEmail;
        this.invitedBy = invitedBy;
        this.tokenHash = tokenHash;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public String getInvitedEmail() {
        return invitedEmail;
    }

    public User getInvitedBy() {
        return invitedBy;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }
}
