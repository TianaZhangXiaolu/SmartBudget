package com.smartbudget.controller;
import com.smartbudget.settlement.Settlement;
import com.smartbudget.settlement.SettlementService;

import com.smartbudget.dto.settlement.CreateSettlementRequest;
import com.smartbudget.dto.settlement.SettlementResponse;
import com.smartbudget.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    // Create a settlement in a project
    @PostMapping("/projects/{projectId}/settlements")
    public ResponseEntity<SettlementResponse> createSettlement(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateSettlementRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        Settlement settlement = settlementService.createSettlement(
                projectId,
                currentUser.getId(),
                request.toUserId(),
                request.amount(),
                request.settledAt(),
                request.note()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SettlementResponse.from(settlement));
    }

    // Get all settlements in a project
    @GetMapping("/projects/{projectId}/settlements")
    public ResponseEntity<List<SettlementResponse>> getProjectSettlements(
            @PathVariable Long projectId,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<SettlementResponse> response =
                settlementService.getProjectSettlements(
                                projectId,
                                currentUser.getId()
                        ).stream()
                        .map(SettlementResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Get settlements made by the current user
    @GetMapping("/settlements/sent")
    public ResponseEntity<List<SettlementResponse>> getSentSettlements(
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<SettlementResponse> response =
                settlementService.getSettlementsFromUser(
                                currentUser.getId()
                        ).stream()
                        .map(SettlementResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Get settlements received by the current user
    @GetMapping("/settlements/received")
    public ResponseEntity<List<SettlementResponse>> getReceivedSettlements(
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<SettlementResponse> response =
                settlementService.getSettlementsToUser(
                                currentUser.getId()
                        ).stream()
                        .map(SettlementResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Get settlements involving the current user in a project
    @GetMapping("/projects/{projectId}/settlements/me")
    public ResponseEntity<List<SettlementResponse>> getMyProjectSettlements(
            @PathVariable Long projectId,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<SettlementResponse> response =
                settlementService.getUserSettlementsInProject(
                                projectId,
                                currentUser.getId()
                        ).stream()
                        .map(SettlementResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }
}
