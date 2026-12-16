
package com.smartbudget.controller;

import com.smartbudget.dto.project.CreateProjectRequest;
import com.smartbudget.dto.project.UpdateProjectRequest;
import com.smartbudget.project.Project;
import com.smartbudget.project.ProjectService;
import com.smartbudget.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    private Authentication authentication;
    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        authentication = mock(Authentication.class);
        user = mock(User.class);
        project = mock(Project.class);

        when(authentication.getPrincipal()).thenReturn(user);
        when(user.getId()).thenReturn(1L);

        when(project.getId()).thenReturn(10L);
        when(project.getName()).thenReturn("Copenhagen Trip");
        when(project.getDescription()).thenReturn("December trip");
        when(project.getCurrency()).thenReturn("EUR");
    }

    // 1. Create project successfully
    @Test
    void shouldCreateProject() throws Exception {

        when(projectService.createProject(
                "Copenhagen Trip",
                "December trip",
                "EUR",
                1L
        )).thenReturn(project);

        mockMvc.perform(post("/api/projects")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Copenhagen Trip",
                                  "description": "December trip",
                                  "currency": "EUR"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Copenhagen Trip"))
                .andExpect(jsonPath("$.description").value("December trip"))
                .andExpect(jsonPath("$.currency").value("EUR"));

        verify(projectService).createProject(
                "Copenhagen Trip",
                "December trip",
                "EUR",
                1L
        );
    }

    // 2. Create project with invalid request
    @Test
    void shouldReturnBadRequestWhenProjectNameIsBlank()
            throws Exception {

        mockMvc.perform(post("/api/projects")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "",
                                  "description": "December trip",
                                  "currency": "EUR"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }

    // 3. Get user's projects
    @Test
    void shouldReturnUserProjects() throws Exception {

        when(projectService.getUserProjects(1L))
                .thenReturn(List.of(project));

        mockMvc.perform(get("/api/projects")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Copenhagen Trip"));

        verify(projectService).getUserProjects(1L);
    }

    // 4. Get project by ID
    @Test
    void shouldReturnProjectById() throws Exception {

        when(projectService.getProjectById(10L, 1L))
                .thenReturn(project);

        mockMvc.perform(get("/api/projects/10")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Copenhagen Trip"));

        verify(projectService).getProjectById(10L, 1L);
    }

    // 5. Update project
    @Test
    void shouldUpdateProject() throws Exception {

        when(projectService.updateProject(
                10L,
                1L,
                "Updated Trip",
                "Updated description"
        )).thenReturn(project);

        when(project.getName()).thenReturn("Updated Trip");
        when(project.getDescription()).thenReturn("Updated description");

        mockMvc.perform(put("/api/projects/10")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Updated Trip",
                                  "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Trip"))
                .andExpect(jsonPath("$.description")
                        .value("Updated description"));

        verify(projectService).updateProject(
                10L,
                1L,
                "Updated Trip",
                "Updated description"
        );
    }

    // 6. Delete project
    @Test
    void shouldDeleteProject() throws Exception {

        doNothing().when(projectService).deleteProject(10L, 1L);

        mockMvc.perform(delete("/api/projects/10")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(projectService).deleteProject(10L, 1L);
    }
}
