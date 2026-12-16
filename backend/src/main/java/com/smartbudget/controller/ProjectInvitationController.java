
package com.smartbudget.controller;

import com.smartbudget.dto.invitation.CreateInvitationRequest;
import com.smartbudget.dto.invitation.InvitationResponse;
import com.smartbudget.projectinvitation.ProjectInvitationService;
import com.smartbudget.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProjectInvitationController {

    private final ProjectInvitationService projectInvitationService;

    public ProjectInvitationController(
            ProjectInvitationService projectInvitationService
    ) {
        this.projectInvitationService = projectInvitationService;
    }

    // Create an invitation
    @PostMapping("/api/projects/{projectId}/invitations")
    public ResponseEntity<InvitationResponse> createInvitation(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateInvitationRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        String rawToken = projectInvitationService.createInvitation(
                projectId,
                request.invitedEmail().trim(),
                currentUser.getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new InvitationResponse(rawToken));
    }



    @GetMapping("/api/invitations/received")
    public ResponseEntity<List<com.smartbudget.dto.invitation.InvitationListResponse>> getReceivedInvitations(
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                projectInvitationService.getReceivedInvitations(currentUser.getId())
        );
    }

    @GetMapping("/api/invitations/sent")
    public ResponseEntity<List<com.smartbudget.dto.invitation.InvitationListResponse>> getSentInvitations(
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                projectInvitationService.getSentInvitations(currentUser.getId())
        );
    }

    @PostMapping("/api/invitations/{invitationId}/accept")
    public ResponseEntity<Void> acceptInvitation(
            @PathVariable Long invitationId,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        projectInvitationService.acceptInvitationById(
                invitationId,
                currentUser.getId()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/invitations/{invitationId}/decline")
    public ResponseEntity<Void> declineInvitation(
            @PathVariable Long invitationId,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        projectInvitationService.declineInvitationById(
                invitationId,
                currentUser.getId()
        );

        return ResponseEntity.noContent().build();
    }
}
