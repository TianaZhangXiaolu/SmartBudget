
package com.smartbudget.service;

import com.smartbudget.project.Project;
import com.smartbudget.projectinvitation.InvitationStatus;
import com.smartbudget.projectinvitation.ProjectInvitation;
import com.smartbudget.projectinvitation.ProjectInvitationService;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectInvitationRepository;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProjectInvitationServiceTest {

    @Autowired
    private ProjectInvitationService projectInvitationService;

    @Autowired
    private ProjectInvitationRepository projectInvitationRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private User owner;
    private User invitedUser;
    private User anotherUser;

    private Project project;

    @BeforeEach
    void setUp() {

        // Create users
        owner = userRepository.save(
                new User(
                        "invitation_owner",
                        "password",
                        "owner@example.com"
                )
        );

        invitedUser = userRepository.save(
                new User(
                        "invited_user",
                        "password",
                        "invited@example.com"
                )
        );

        anotherUser = userRepository.save(
                new User(
                        "another_user",
                        "password",
                        "another@example.com"
                )
        );

        // Create project
        project = projectRepository.save(
                new Project(
                        "Invitation Test Project",
                        "Project for invitation tests",
                        owner,
                        "EUR"
                )
        );

        // Add owner membership
        projectMemberRepository.save(
                new ProjectMember(
                        project,
                        owner,
                        ProjectRole.OWNER
                )
        );
    }

    // ==========================================
    // 1. Create Invitation Tests
    // ==========================================

    @Test
    void shouldCreateInvitationSuccessfully() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        assertNotNull(token);
        assertFalse(token.isBlank());

        List<ProjectInvitation> invitations =
                projectInvitationRepository.findByProject_Id(
                        project.getId()
                );

        assertEquals(1, invitations.size());

        ProjectInvitation invitation = invitations.get(0);

        assertEquals(
                invitedUser.getEmail(),
                invitation.getInvitedEmail()
        );

        assertEquals(
                InvitationStatus.PENDING,
                invitation.getStatus()
        );

        assertNotNull(invitation.getTokenHash());

        // The raw token should not be stored in the database
        assertNotEquals(token, invitation.getTokenHash());
    }

    @Test
    void shouldNormalizeInvitationEmail() {

        projectInvitationService.createInvitation(
                project.getId(),
                "  INVITED@EXAMPLE.COM  ",
                owner.getId()
        );

        List<ProjectInvitation> invitations =
                projectInvitationRepository.findByProject_Id(
                        project.getId()
                );

        assertEquals(1, invitations.size());

        assertEquals(
                "invited@example.com",
                invitations.get(0).getInvitedEmail()
        );
    }

    @Test
    void shouldRejectInvitationForExistingProjectMember() {

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.createInvitation(
                        project.getId(),
                        owner.getEmail(),
                        owner.getId()
                )
        );
    }

    @Test
    void shouldRejectDuplicatePendingInvitation() {

        projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.createInvitation(
                        project.getId(),
                        invitedUser.getEmail(),
                        owner.getId()
                )
        );
    }

    // ==========================================
    // 2. Accept Invitation Tests
    // ==========================================

    @Test
    void shouldAcceptInvitationSuccessfully() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        ProjectMember membership =
                projectInvitationService.acceptInvitation(
                        token,
                        invitedUser.getId()
                );

        assertNotNull(membership);

        assertEquals(
                project.getId(),
                membership.getProject().getId()
        );

        assertEquals(
                invitedUser.getId(),
                membership.getUser().getId()
        );

        assertEquals(
                ProjectRole.MEMBER,
                membership.getRole()
        );

        assertTrue(
                projectMemberRepository.existsByProject_IdAndUser_Id(
                        project.getId(),
                        invitedUser.getId()
                )
        );

        List<ProjectInvitation> invitations =
                projectInvitationRepository.findByProject_Id(
                        project.getId()
                );

        assertEquals(
                InvitationStatus.ACCEPTED,
                invitations.get(0).getStatus()
        );
    }

    @Test
    void shouldRejectInvitationAcceptedByWrongUser() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.acceptInvitation(
                        token,
                        anotherUser.getId()
                )
        );

        assertFalse(
                projectMemberRepository.existsByProject_IdAndUser_Id(
                        project.getId(),
                        anotherUser.getId()
                )
        );
    }

    @Test
    void shouldRejectInvalidInvitationToken() {

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.acceptInvitation(
                        "invalid-token",
                        invitedUser.getId()
                )
        );
    }

    @Test
    void shouldRejectAlreadyAcceptedInvitation() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        projectInvitationService.acceptInvitation(
                token,
                invitedUser.getId()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.acceptInvitation(
                        token,
                        invitedUser.getId()
                )
        );
    }

    // ==========================================
    // 3. Decline Invitation Tests
    // ==========================================

    @Test
    void shouldDeclineInvitationSuccessfully() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        projectInvitationService.declineInvitation(
                token,
                invitedUser.getId()
        );

        List<ProjectInvitation> invitations =
                projectInvitationRepository.findByProject_Id(
                        project.getId()
                );

        assertEquals(
                InvitationStatus.DECLINED,
                invitations.get(0).getStatus()
        );

        assertFalse(
                projectMemberRepository.existsByProject_IdAndUser_Id(
                        project.getId(),
                        invitedUser.getId()
                )
        );
    }

    @Test
    void shouldRejectDecliningInvitationByWrongUser() {

        String token = projectInvitationService.createInvitation(
                project.getId(),
                invitedUser.getEmail(),
                owner.getId()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> projectInvitationService.declineInvitation(
                        token,
                        anotherUser.getId()
                )
        );
    }
}
