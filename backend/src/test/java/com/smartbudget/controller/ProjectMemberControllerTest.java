
package com.smartbudget.controller;

import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.controller.ProjectMemberController;
import com.smartbudget.projectmember.ProjectMemberService;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectMemberController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectMemberService projectMemberService;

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

    // 1. Get project members
    @Test
    void getProjectMembers_shouldReturnMembers() throws Exception {
        ProjectMember member = mock(ProjectMember.class);
        User memberUser = mock(User.class);

        when(member.getId()).thenReturn(1L);
        when(member.getUser()).thenReturn(memberUser);
        when(member.getRole()).thenReturn(ProjectRole.OWNER);
        when(member.getJoinedAt())
                .thenReturn(OffsetDateTime.parse("2026-12-01T10:00:00Z"));

        when(memberUser.getId()).thenReturn(10L);
        when(memberUser.getUsername()).thenReturn("tiana");
        when(memberUser.getEmail()).thenReturn("tiana@example.com");

        when(projectMemberService.getProjectMembers(1L, 10L))
                .thenReturn(List.of(member));

        mockMvc.perform(get("/api/projects/1/members")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].userId").value(10))
                .andExpect(jsonPath("$[0].username").value("tiana"))
                .andExpect(jsonPath("$[0].email")
                        .value("tiana@example.com"))
                .andExpect(jsonPath("$[0].role").value("OWNER"));

        verify(projectMemberService)
                .getProjectMembers(1L, 10L);
    }

    // 2. Remove a member
    @Test
    void removeMember_shouldReturnNoContent() throws Exception {

        mockMvc.perform(delete("/api/projects/1/members/20")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectMemberService)
                .removeMember(1L, 20L, 10L);
    }

    // 3. Leave a project
    @Test
    void leaveProject_shouldReturnNoContent() throws Exception {

        mockMvc.perform(delete("/api/projects/1/members/me")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectMemberService)
                .leaveProject(1L, 10L);
    }
}
