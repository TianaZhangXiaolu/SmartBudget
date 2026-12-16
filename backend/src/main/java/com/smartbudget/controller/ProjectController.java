
package com.smartbudget.controller;

import com.smartbudget.dto.project.CreateProjectRequest;
import com.smartbudget.dto.project.UpdateProjectRequest;
import com.smartbudget.dto.project.ProjectResponse;
import com.smartbudget.project.Project;
import com.smartbudget.project.ProjectService;
import com.smartbudget.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // POST /api/projects
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        Project project = projectService.createProject(
                request.name().trim(),
                request.description(),
                request.currency().toUpperCase(Locale.ROOT),
                currentUser.getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(project));
    }

    // GET /api/projects
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getUserProjects(
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        List<ProjectResponse> projects =
                projectService.getUserProjects(currentUser.getId())
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(projects);
    }

    // GET /api/projects/{projectId}
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        Project project = projectService.getProjectById(
                projectId,
                currentUser.getId()
        );

        return ResponseEntity.ok(toResponse(project));
    }

    // PUT /api/projects/{projectId}
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        Project project = projectService.updateProject(
                projectId,
                currentUser.getId(),
                request.name(),
                request.description()
        );

        return ResponseEntity.ok(toResponse(project));
    }

    // DELETE /api/projects/{projectId}
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        projectService.deleteProject(
                projectId,
                currentUser.getId()
        );

        return ResponseEntity.noContent().build();
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCurrency()
        );
    }
}
