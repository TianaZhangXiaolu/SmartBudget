
package com.smartbudget.projectinvitation;

import com.smartbudget.project.Project;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectInvitationRepository;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
public class ProjectInvitationService {

    private final ProjectInvitationRepository projectInvitationRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public ProjectInvitationService(
            ProjectInvitationRepository projectInvitationRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository
    ) {
        this.projectInvitationRepository = projectInvitationRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    // Create a project invitation
    @Transactional
    public String createInvitation(
            Long projectId,
            String invitedEmail,
            Long invitedByUserId
    ) {

        String normalizedEmail = invitedEmail.trim().toLowerCase(Locale.ROOT);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        User inviter = userRepository.findById(invitedByUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inviter not found"));

        // Inviter must be a project member
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, invitedByUserId)) {
            throw new IllegalArgumentException(
                    "Only project members can invite others");
        }

        // Check whether the invited user is already a project member
        userRepository.findByEmail(normalizedEmail).ifPresent(invitedUser -> {
            if (projectMemberRepository.existsByProject_IdAndUser_Id(
                    projectId, invitedUser.getId())) {
                throw new IllegalArgumentException(
                        "User is already a project member");
            }
        });

        // Check for an existing pending invitation
        if (projectInvitationRepository
                .existsByProject_IdAndInvitedEmailIgnoreCaseAndStatus(
                        projectId,
                        normalizedEmail,
                        InvitationStatus.PENDING
                )) {
            throw new IllegalArgumentException(
                    "A pending invitation already exists");
        }

        // Generate a secure random token
        String rawToken = generateToken();

        // Store only the token hash
        String tokenHash = hashToken(rawToken);

        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(7);

        ProjectInvitation invitation = new ProjectInvitation(
                project,
                normalizedEmail,
                inviter,
                tokenHash,
                InvitationStatus.PENDING,
                expiresAt
        );

        projectInvitationRepository.save(invitation);

        // Return the raw token for the invitation link/email
        return rawToken;
    }


    // Accept a project invitation
    @Transactional
    public ProjectMember acceptInvitation(
            String rawToken,
            Long userId
    ) {

        String tokenHash = hashToken(rawToken);

        ProjectInvitation invitation = projectInvitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid invitation token"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Invitation is no longer pending");
        }

        if (!invitation.getExpiresAt().isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Invitation has expired");
        }

        // The logged-in user's email must match the invited email
        if (!invitation.getInvitedEmail().equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Invitation email does not match user email");
        }

        Project project = invitation.getProject();

        // Prevent duplicate membership
        if (projectMemberRepository.existsByProject_IdAndUser_Id(
                project.getId(), userId)) {
            throw new IllegalArgumentException(
                    "User is already a project member");
        }

        ProjectMember membership = new ProjectMember(
                project,
                user,
                ProjectRole.MEMBER
        );

        ProjectMember savedMembership =
                projectMemberRepository.save(membership);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        projectInvitationRepository.save(invitation);

        return savedMembership;
    }


    // Decline a project invitation
    @Transactional
    public ProjectInvitation declineInvitation(
            String rawToken,
            Long userId
    ) {

        String tokenHash = hashToken(rawToken);

        ProjectInvitation invitation = projectInvitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid invitation token"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Invitation is no longer pending");
        }

        if (!invitation.getExpiresAt().isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Invitation has expired");
        }

        if (!invitation.getInvitedEmail().equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Invitation email does not match user email");
        }

        invitation.setStatus(InvitationStatus.DECLINED);

        return projectInvitationRepository.save(invitation);
    }


    // Mark an expired invitation as EXPIRED
    @Transactional
    public ProjectInvitation expireInvitation(Long invitationId) {

        ProjectInvitation invitation = projectInvitationRepository
                .findById(invitationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invitation not found"));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending invitations can expire");
        }

        if (invitation.getExpiresAt().isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invitation has not expired yet");
        }

        invitation.setStatus(InvitationStatus.EXPIRED);

        return projectInvitationRepository.save(invitation);
    }


    // Generate a cryptographically secure random token
    private String generateToken() {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }


    // Hash the token using SHA-256
    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available", e);
        }
    }
    @Transactional(readOnly = true)
    public List<com.smartbudget.dto.invitation.InvitationListResponse> getReceivedInvitations(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return projectInvitationRepository
                .findByInvitedEmailIgnoreCase(user.getEmail())
                .stream()
                .map(this::toInvitationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<com.smartbudget.dto.invitation.InvitationListResponse> getSentInvitations(Long userId) {
        return projectInvitationRepository
                .findByInvitedBy_Id(userId)
                .stream()
                .map(this::toInvitationResponse)
                .toList();
    }

    private com.smartbudget.dto.invitation.InvitationListResponse toInvitationResponse(ProjectInvitation invitation) {
        return new com.smartbudget.dto.invitation.InvitationListResponse(
                invitation.getId(),
                invitation.getProject().getId(),
                invitation.getProject().getName(),
                invitation.getProject().getCurrency(),
                invitation.getInvitedEmail(),
                invitation.getInvitedBy().getUsername(),
                invitation.getStatus(),
                invitation.getExpiresAt(),
                invitation.getCreatedAt()
        );
    }
    @Transactional
    public ProjectMember acceptInvitationById(Long invitationId, Long userId) {
        ProjectInvitation invitation = projectInvitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        validateInvitation(invitation, user);

        Project project = invitation.getProject();

        if (projectMemberRepository.existsByProject_IdAndUser_Id(
                project.getId(), userId)) {
            throw new IllegalArgumentException("User is already a project member");
        }

        ProjectMember membership = new ProjectMember(
                project,
                user,
                ProjectRole.MEMBER
        );

        ProjectMember savedMembership = projectMemberRepository.save(membership);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        projectInvitationRepository.save(invitation);

        return savedMembership;
    }
    @Transactional
    public ProjectInvitation declineInvitationById(Long invitationId, Long userId) {
        ProjectInvitation invitation = projectInvitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        validateInvitation(invitation, user);

        invitation.setStatus(InvitationStatus.DECLINED);

        return projectInvitationRepository.save(invitation);
    }
    private void validateInvitation(ProjectInvitation invitation, User user) {
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }

        if (!invitation.getExpiresAt().isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Invitation has expired");
        }

        if (!invitation.getInvitedEmail().equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Invitation email does not match user email"
            );
        }
    }
}
