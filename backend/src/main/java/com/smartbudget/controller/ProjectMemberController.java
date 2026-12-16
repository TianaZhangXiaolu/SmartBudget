
package com.smartbudget.controller;

import com.smartbudget.dto.projectmember.ProjectMemberResponse;
import com.smartbudget.projectmember.ProjectMemberService;
import com.smartbudget.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(
            ProjectMemberService projectMemberService
    ) {
        this.projectMemberService = projectMemberService;
    }

    // Get all members of a project
    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getProjectMembers(
            @PathVariable Long projectId,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<ProjectMemberResponse> response =
                projectMemberService.getProjectMembers(
                                projectId,
                                currentUser.getId()
                        ).stream()
                        .map(ProjectMemberResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Remove a member from a project (OWNER only)
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        projectMemberService.removeMember(
                projectId,
                userId,
                currentUser.getId()
        );

        return ResponseEntity.noContent().build();
    }

    // Leave a project
    @DeleteMapping("/me")
    public ResponseEntity<Void> leaveProject(
            @PathVariable Long projectId,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        projectMemberService.leaveProject(
                projectId,
                currentUser.getId()
        );

        return ResponseEntity.noContent().build();
    }
}
