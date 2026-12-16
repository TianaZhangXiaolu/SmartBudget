package com.smartbudget.service;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryService;
import com.smartbudget.categories.CategoryType;
import com.smartbudget.project.Project;
import com.smartbudget.projectmember.ProjectMember;
import com.smartbudget.projectmember.ProjectRole;
import com.smartbudget.repository.ProjectMemberRepository;
import com.smartbudget.repository.ProjectRepository;
import com.smartbudget.repository.TransactionSplitRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.transaction.Transaction;
import com.smartbudget.transaction.TransactionService;
import com.smartbudget.transactionsplit.TransactionSplit;
import com.smartbudget.transaction.TransactionType;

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
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private TransactionSplitRepository transactionSplitRepository;



    // Test data
    private User savedUser;
    private User savedUser2;

    private Category expenseCategory;
    private Category incomeCategory;

    private Project project;


    // Prepare test data before each test
    @BeforeEach
    void setUp() {

        // Create first user
        User user = new User(
                "testuser1",
                "password",
                "testuser1@example.com"
        );

        savedUser = userRepository.save(user);


        // Create second user
        User user2 = new User(
                "testuser2",
                "password",
                "testuser2@example.com"
        );

        savedUser2 = userRepository.save(user2);


        // Create categories
        expenseCategory = categoryService.createCategory(
                "train tickets",
                CategoryType.EXPENSE,
                savedUser.getId()
        );

        incomeCategory = categoryService.createCategory(
                "salary",
                CategoryType.INCOME,
                savedUser.getId()
        );


        // Create project
        project = new Project(
                "Travel Project",
                "Test project",
                savedUser,
                "EUR"
        );

        project = projectRepository.save(project);


        // Add project owner
        ProjectMember ownerMembership = new ProjectMember(
                project,
                savedUser,
                ProjectRole.OWNER
        );

        projectMemberRepository.save(ownerMembership);


        // Add second project member
        ProjectMember memberMembership = new ProjectMember(
                project,
                savedUser2,
                ProjectRole.MEMBER
        );

        projectMemberRepository.save(memberMembership);
    }


    // ==========================================
    // 1. Personal Transaction Tests
    // ==========================================

    @Test
    void shouldCreatePersonalExpenseSuccessfully() {

        Transaction transaction = transactionService.createPersonalTransaction(
                TransactionType.EXPENSE,
                new BigDecimal("20.00"),
                "EUR",
                "Train tickets",
                OffsetDateTime.now(),
                savedUser.getId(),
                expenseCategory.getId()
        );

        // Check transaction type
        assertEquals(TransactionType.EXPENSE, transaction.getType());

        // Check amount
        assertEquals(
                new BigDecimal("20.00"),
                transaction.getAmount()
        );

        // Check owner
        assertEquals(
                savedUser.getId(),
                transaction.getOwner().getId()
        );

        // Check payer
        assertEquals(
                savedUser.getId(),
                transaction.getPaidBy().getId()
        );

        // Check creator
        assertEquals(
                savedUser.getId(),
                transaction.getCreatedBy().getId()
        );

        // Check category
        assertEquals(
                expenseCategory.getId(),
                transaction.getCategory().getId()
        );

        // Check currency
        assertEquals("EUR", transaction.getCurrency());

        // Personal transaction has no project
        assertNull(transaction.getProject());
    }


    @Test
    void shouldCreatePersonalIncomeSuccessfully() {

        Transaction transaction = transactionService.createPersonalTransaction(
                TransactionType.INCOME,
                new BigDecimal("2500.00"),
                "EUR",
                "Monthly salary",
                OffsetDateTime.now(),
                savedUser.getId(),
                incomeCategory.getId()
        );

        // Check transaction type
        assertEquals(TransactionType.INCOME, transaction.getType());

        // Check owner
        assertEquals(
                savedUser.getId(),
                transaction.getOwner().getId()
        );

        // Income has no payer
        assertNull(transaction.getPaidBy());

        // Check creator
        assertEquals(
                savedUser.getId(),
                transaction.getCreatedBy().getId()
        );

        // Check category
        assertEquals(
                incomeCategory.getId(),
                transaction.getCategory().getId()
        );

        // Personal transaction has no project
        assertNull(transaction.getProject());
    }


    // ==========================================
    // 2. Personal Transaction Validation Tests
    // ==========================================

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createPersonalTransaction(
                    TransactionType.EXPENSE,
                    BigDecimal.ZERO,
                    "EUR",
                    "Invalid expense",
                    OffsetDateTime.now(),
                    savedUser.getId(),
                    expenseCategory.getId()
            );
        });
    }


    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createPersonalTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("-10.00"),
                    "EUR",
                    "Invalid expense",
                    OffsetDateTime.now(),
                    savedUser.getId(),
                    expenseCategory.getId()
            );
        });
    }


    @Test
    void shouldRejectCategoryWithWrongType() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createPersonalTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("20.00"),
                    "EUR",
                    "Invalid category",
                    OffsetDateTime.now(),
                    savedUser.getId(),
                    incomeCategory.getId()
            );
        });
    }


    @Test
    void shouldRejectCategoryBelongingToAnotherUser() {

        Category otherUserCategory = categoryService.createCategory(
                "other user expense",
                CategoryType.EXPENSE,
                savedUser2.getId()
        );

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createPersonalTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("20.00"),
                    "EUR",
                    "Invalid category ownership",
                    OffsetDateTime.now(),
                    savedUser.getId(),
                    otherUserCategory.getId()
            );
        });
    }


    // ==========================================
    // 3. Project Transaction Tests
    // ==========================================

    @Test
    void shouldCreateProjectExpenseSuccessfully() {

        Transaction transaction = transactionService.createProjectTransaction(
                TransactionType.EXPENSE,
                new BigDecimal("100.00"),
                "EUR",
                "Dinner",
                OffsetDateTime.now(),
                project.getId(),
                savedUser.getId(),
                savedUser.getId(),
                List.of(savedUser.getId(), savedUser2.getId()),
                expenseCategory.getId()
        );

        // Check transaction type
        assertEquals(TransactionType.EXPENSE, transaction.getType());

        // Project transaction has no personal owner
        assertNull(transaction.getOwner());

        // Check project
        assertEquals(
                project.getId(),
                transaction.getProject().getId()
        );

        // Check payer
        assertEquals(
                savedUser.getId(),
                transaction.getPaidBy().getId()
        );

        // Check amount
        assertEquals(
                new BigDecimal("100.00"),
                transaction.getAmount()
        );

        // Check splits
        List<TransactionSplit> splits =
                transactionSplitRepository.findByTransaction_Id(
                        transaction.getId()
                );

        assertEquals(2, splits.size());

        // Each participant pays EUR 50.00
        assertTrue(
                splits.stream().allMatch(
                        split -> split.getShareAmount()
                                .compareTo(new BigDecimal("50.00")) == 0
                )
        );
    }


    // ==========================================
    // 4. Project Transaction Validation Tests
    // ==========================================

    @Test
    void shouldRejectProjectIncome() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createProjectTransaction(
                    TransactionType.INCOME,
                    new BigDecimal("100.00"),
                    "EUR",
                    "Invalid project income",
                    OffsetDateTime.now(),
                    project.getId(),
                    savedUser.getId(),
                    savedUser.getId(),
                    List.of(savedUser.getId()),
                    null
            );
        });
    }


    @Test
    void shouldRejectProjectExpenseWithWrongCurrency() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createProjectTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("100.00"),
                    "USD",
                    "Wrong currency",
                    OffsetDateTime.now(),
                    project.getId(),
                    savedUser.getId(),
                    savedUser.getId(),
                    List.of(savedUser.getId()),
                    null
            );
        });
    }


    @Test
    void shouldRejectPayerWhoIsNotParticipant() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createProjectTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("100.00"),
                    "EUR",
                    "Invalid payer",
                    OffsetDateTime.now(),
                    project.getId(),
                    savedUser.getId(),
                    savedUser2.getId(),
                    List.of(savedUser.getId()),
                    null
            );
        });
    }


    @Test
    void shouldRejectDuplicateParticipants() {

        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createProjectTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("100.00"),
                    "EUR",
                    "Duplicate participants",
                    OffsetDateTime.now(),
                    project.getId(),
                    savedUser.getId(),
                    savedUser.getId(),
                    List.of(savedUser.getId(), savedUser.getId()),
                    null
            );
        });
    }

}