package com.smartbudget.repository;

import com.smartbudget.projectinvitation.InvitationStatus;
import com.smartbudget.projectinvitation.ProjectInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectInvitationRepository extends JpaRepository<ProjectInvitation, Long> {
    Optional<ProjectInvitation> findByTokenHash(String tokenHash);

    List<ProjectInvitation> findByProject_Id(Long projectId);
    List<ProjectInvitation> findByInvitedEmailIgnoreCase(
            String invitedEmail
    );

    List<ProjectInvitation> findByInvitedEmailIgnoreCaseAndStatus(
            String invitedEmail,
            InvitationStatus status
    );

    boolean existsByProject_IdAndInvitedEmailIgnoreCaseAndStatus(
            Long projectId,
            String invitedEmail,
            InvitationStatus status
    );
    List<ProjectInvitation> findByInvitedBy_Id(Long userId);

}
