
package com.smartbudget.controller;

import com.smartbudget.projectinvitation.ProjectInvitation;
import com.smartbudget.projectinvitation.ProjectInvitationService;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectInvitationController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectInvitationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectInvitationService projectInvitationService;

    private User currentUser;

    private UsernamePasswordAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        currentUser = mock(User.class);
        when(currentUser.getId()).thenReturn(10L);

        authentication = new UsernamePasswordAuthenticationToken(
                currentUser, null
        );
    }

    // 1. Create invitation successfully
    @Test
    void createInvitation_shouldReturnCreated_whenRequestIsValid()
            throws Exception {

        when(projectInvitationService.createInvitation(
                1L, "friend@example.com", 10L
        )).thenReturn("raw-invitation-token");

        mockMvc.perform(post("/api/projects/1/invitations")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "invitedEmail": "friend@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invitationToken")
                        .value("raw-invitation-token"));

        verify(projectInvitationService).createInvitation(
                1L, "friend@example.com", 10L
        );
    }

    // 2. Invalid email should be rejected
    @Test
    void createInvitation_shouldReturnBadRequest_whenEmailIsInvalid()
            throws Exception {

        mockMvc.perform(post("/api/projects/1/invitations")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "invitedEmail": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectInvitationService);
    }

    // 3. Accept invitation successfully
    @Test
    void acceptInvitation_shouldReturnNoContent() throws Exception {

        ProjectMember membership = mock(ProjectMember.class);

        when(projectInvitationService.acceptInvitation(
                "raw-token", 10L
        )).thenReturn(membership);

        mockMvc.perform(post("/api/invitations/raw-token/accept")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectInvitationService).acceptInvitation(
                "raw-token", 10L
        );
    }

    // 4. Decline invitation successfully
    @Test
    void declineInvitation_shouldReturnNoContent() throws Exception {

        when(projectInvitationService.declineInvitation(
                "raw-token", 10L
        )).thenReturn(mock(ProjectInvitation.class));

        mockMvc.perform(post("/api/invitations/raw-token/decline")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectInvitationService).declineInvitation(
                "raw-token", 10L
        );
    }
}
