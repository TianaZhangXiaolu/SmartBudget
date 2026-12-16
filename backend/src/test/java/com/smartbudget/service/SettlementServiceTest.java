
package com.smartbudget.service;

import com.smartbudget.project.Project;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.SettlementRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.settlement.Settlement;
import com.smartbudget.settlement.SettlementService;
import com.smartbudget.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class SettlementServiceTest {

    @Autowired
    private SettlementService settlementService;

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    private User user1;
    private User user2;
    private User outsider;

    private Project project;

    @BeforeEach
    void setUp() {

        // Create users
        user1 = userRepository.save(
                new User(
                        "settlement_user1",
                        "password",
                        "settlement1@example.com"
                )
        );

        user2 = userRepository.save(
                new User(
                        "settlement_user2",
                        "password",
                        "settlement2@example.com"
                )
        );

        outsider = userRepository.save(
                new User(
                        "settlement_outsider",
                        "password",
                        "outsider@example.com"
                )
        );

        // Create project
        project = projectRepository.save(
                new Project(
                        "Settlement Test Project",
                        "Project for settlement tests",
                        user1,
                        "EUR"
                )
        );

        // Add project members
        projectMemberRepository.save(
                new ProjectMember(
                        project,
                        user1,
                        ProjectRole.OWNER
                )
        );

        projectMemberRepository.save(
                new ProjectMember(
                        project,
                        user2,
                        ProjectRole.MEMBER
                )
        );
    }

    // ==========================================
    // 1. Create Settlement Tests
    // ==========================================

    @Test
    void shouldCreateSettlementSuccessfully() {

        Settlement settlement = settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("50.00"),
                OffsetDateTime.now(),
                "Dinner reimbursement"
        );

        assertNotNull(settlement.getId());

        assertEquals(
                project.getId(),
                settlement.getProject().getId()
        );

        assertEquals(
                user1.getId(),
                settlement.getFromUser().getId()
        );

        assertEquals(
                user2.getId(),
                settlement.getToUser().getId()
        );

        assertEquals(
                0,
                settlement.getAmount().compareTo(
                        new BigDecimal("50.00")
                )
        );

        assertEquals(
                "Dinner reimbursement",
                settlement.getNote()
        );
    }

    @Test
    void shouldUseCurrentTimeWhenSettledAtIsNull() {

        OffsetDateTime beforeCreation = OffsetDateTime.now();

        Settlement settlement = settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("30.00"),
                null,
                "Test settlement"
        );

        OffsetDateTime afterCreation = OffsetDateTime.now();

        assertNotNull(settlement.getSettledAt());

        assertFalse(
                settlement.getSettledAt().isBefore(beforeCreation)
        );

        assertFalse(
                settlement.getSettledAt().isAfter(afterCreation)
        );
    }

    // ==========================================
    // 2. Validation Tests
    // ==========================================

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(
                        project.getId(),
                        user1.getId(),
                        user2.getId(),
                        BigDecimal.ZERO,
                        OffsetDateTime.now(),
                        "Invalid settlement"
                )
        );
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(
                        project.getId(),
                        user1.getId(),
                        user2.getId(),
                        new BigDecimal("-10.00"),
                        OffsetDateTime.now(),
                        "Invalid settlement"
                )
        );
    }

    @Test
    void shouldRejectSameFromAndToUser() {

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(
                        project.getId(),
                        user1.getId(),
                        user1.getId(),
                        new BigDecimal("50.00"),
                        OffsetDateTime.now(),
                        "Invalid settlement"
                )
        );
    }

    @Test
    void shouldRejectFromUserWhoIsNotProjectMember() {

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(
                        project.getId(),
                        outsider.getId(),
                        user2.getId(),
                        new BigDecimal("50.00"),
                        OffsetDateTime.now(),
                        "Invalid settlement"
                )
        );
    }

    @Test
    void shouldRejectToUserWhoIsNotProjectMember() {

        assertThrows(
                IllegalArgumentException.class,
                () -> settlementService.createSettlement(
                        project.getId(),
                        user1.getId(),
                        outsider.getId(),
                        new BigDecimal("50.00"),
                        OffsetDateTime.now(),
                        "Invalid settlement"
                )
        );
    }

    // ==========================================
    // 3. Query Settlement Tests
    // ==========================================

    @Test
    void shouldGetProjectSettlements() {

        settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("30.00"),
                OffsetDateTime.now().minusDays(1),
                "First settlement"
        );

        settlementService.createSettlement(
                project.getId(),
                user2.getId(),
                user1.getId(),
                new BigDecimal("20.00"),
                OffsetDateTime.now(),
                "Second settlement"
        );

        List<Settlement> settlements =
                settlementService.getProjectSettlements(
                        project.getId(),
                        user1.getId()
                );

        assertEquals(2, settlements.size());

        // Results should be ordered by settledAt descending
        assertTrue(
                settlements.get(0).getSettledAt()
                        .isAfter(settlements.get(1).getSettledAt())
        );
    }

    @Test
    void shouldGetSettlementsFromUser() {

        settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("30.00"),
                OffsetDateTime.now(),
                "Payment sent"
        );

        List<Settlement> settlements =
                settlementService.getSettlementsFromUser(
                        user1.getId()
                );

        assertEquals(1, settlements.size());

        assertEquals(
                user1.getId(),
                settlements.get(0).getFromUser().getId()
        );
    }

    @Test
    void shouldGetSettlementsToUser() {

        settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("30.00"),
                OffsetDateTime.now(),
                "Payment received"
        );

        List<Settlement> settlements =
                settlementService.getSettlementsToUser(
                        user2.getId()
                );

        assertEquals(1, settlements.size());

        assertEquals(
                user2.getId(),
                settlements.get(0).getToUser().getId()
        );
    }

    @Test
    void shouldGetUserSettlementsInProject() {

        settlementService.createSettlement(
                project.getId(),
                user1.getId(),
                user2.getId(),
                new BigDecimal("30.00"),
                OffsetDateTime.now().minusDays(1),
                "Payment sent"
        );

        settlementService.createSettlement(
                project.getId(),
                user2.getId(),
                user1.getId(),
                new BigDecimal("20.00"),
                OffsetDateTime.now(),
                "Payment received"
        );

        List<Settlement> settlements =
                settlementService.getUserSettlementsInProject(
                        project.getId(),
                        user1.getId()
                );

        assertEquals(2, settlements.size());
    }
}
