
package com.smartbudget.settlement;

import com.smartbudget.project.Project;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.SettlementRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    public SettlementService(
            SettlementRepository settlementRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository
    ) {
        this.settlementRepository = settlementRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    // Create a settlement record
    @Transactional
    public Settlement createSettlement(
            Long projectId,
            Long fromUserId,
            Long toUserId,
            BigDecimal amount,
            OffsetDateTime settledAt,
            String note
    ) {

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Settlement amount must be greater than zero");
        }

        // Validate users
        if (fromUserId == null || toUserId == null) {
            throw new IllegalArgumentException(
                    "Both payer and receiver are required");
        }

        // Payer and receiver must be different
        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException(
                    "Payer and receiver must be different");
        }

        // Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        // Find payer
        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payer not found"));

        // Find receiver
        User toUser = userRepository.findById(toUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Receiver not found"));

        // Both users must be project members
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, fromUserId)) {
            throw new IllegalArgumentException(
                    "Payer is not a project member");
        }

        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, toUserId)) {
            throw new IllegalArgumentException(
                    "Receiver is not a project member");
        }

        // Use current time if no settlement time was provided
        OffsetDateTime actualSettledAt =
                settledAt != null ? settledAt : OffsetDateTime.now();

        Settlement settlement = new Settlement(
                project,
                fromUser,
                toUser,
                amount,
                actualSettledAt,
                note
        );

        return settlementRepository.save(settlement);
    }

    // Get all settlements for a project
    @Transactional(readOnly = true)
    public List<Settlement> getProjectSettlements(
            Long projectId,
            Long userId
    ) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

        // Current user must be a project member
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, userId)) {
            throw new IllegalArgumentException(
                    "User is not a project member");
        }

        return settlementRepository
                .findByProject_IdOrderBySettledAtDesc(projectId);
    }

    // Get settlements made by a user
    @Transactional(readOnly = true)
    public List<Settlement> getSettlementsFromUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }

        return settlementRepository
                .findByFromUser_IdOrderBySettledAtDesc(userId);
    }

    // Get settlements received by a user
    @Transactional(readOnly = true)
    public List<Settlement> getSettlementsToUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }

        return settlementRepository
                .findByToUser_IdOrderBySettledAtDesc(userId);
    }

    // Get settlements involving a user in a specific project
    @Transactional(readOnly = true)
    public List<Settlement> getUserSettlementsInProject(
            Long projectId,
            Long userId
    ) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, userId)) {
            throw new IllegalArgumentException(
                    "User is not a project member");
        }

        // Settlements paid by the user
        List<Settlement> sent = settlementRepository
                .findByProject_IdAndFromUser_Id(projectId, userId);

        // Settlements received by the user
        List<Settlement> received = settlementRepository
                .findByProject_IdAndToUser_Id(projectId, userId);

        List<Settlement> result = new ArrayList<>(sent);
        result.addAll(received);

        result.sort((a, b) ->
                b.getSettledAt().compareTo(a.getSettledAt()));

        return result;
    }
}
