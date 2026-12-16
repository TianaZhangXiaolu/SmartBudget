package com.smartbudget.transaction;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryType;
import com.smartbudget.project.Project;
import com.smartbudget.repository.*;
import com.smartbudget.transactionsplit.TransactionSplit;
import com.smartbudget.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final CategoryRepository categoryRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TransactionSplitRepository transactionSplitRepository;
    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository,
                              ProjectRepository projectRepository, CategoryRepository categoryRepository,
                              ProjectMemberRepository projectMemberRepository, TransactionSplitRepository transactionSplitRepository){
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.categoryRepository = categoryRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.transactionSplitRepository = transactionSplitRepository;

    }
    @Transactional
    public Transaction createPersonalTransaction(
            TransactionType type,
            BigDecimal amount,
            String currency,
            String description,
            //User createdBy,
            //User owner,
            //User paidBy,
           // Project project,
            //Category category,
            OffsetDateTime occurredAt,
            Long userId,
            Long categoryId

    ){

        // Validate type
        if (type == null){
            throw new IllegalArgumentException("Transaction type is required");
        }
        //1. Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }

        // 2. Find current user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 3. Find and validate category
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Category not found"));
            if (category.getUser() != null
                    && !category.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("You cannot use this category");
            }
            if (category.getType() != CategoryType.valueOf(type.name())) {
                throw new IllegalArgumentException("Category type does not match transaction type");
            }
        }

        // 4. Determine paidBy
        User paidBy = null;

        if (type == TransactionType.EXPENSE){
            paidBy = user;
        }

        // 5. Create Transaction entity
        Transaction transaction = new Transaction(
                type,
                amount,
                currency,
                description,
                user,
                user,
                paidBy,
                null,
                category,
                occurredAt
        );

        // 6. Save and return
        return transactionRepository.save(transaction);

    }
    @Transactional
    public Transaction createProjectTransaction(
            TransactionType type,
            BigDecimal amount,
            String currency,
            String description,
            OffsetDateTime occurredAt,
            Long projectId,
            Long userId,
            Long paidByUserId,
            List<Long> participantUserIds,
            Long categoryId
    ) {
        // 1. Validate transaction type
        if (type != TransactionType.EXPENSE) {
            throw new IllegalArgumentException(
                    "Project transactions can only be EXPENSE"
            );
        }

        // 2. Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // 3. Validate participant list
        if (participantUserIds == null || participantUserIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one participant is required"
            );
        }

        Set<Long> uniqueIds = new HashSet<>(participantUserIds);

        if (participantUserIds.size() != uniqueIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate participants are not allowed"
            );
        }

        // 4. Find project
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        // 5. Validate currency
        if (currency == null || !currency.equals(project.getCurrency())) {
            throw new IllegalArgumentException(
                    "Transaction currency must match project currency"
            );
        }

        // 6. Find current user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 7. Validate current user is a project member
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, userId)) {
            throw new IllegalArgumentException(
                    "You are not a member of this project"
            );
        }

        // 8. Find payer
        User paidBy = userRepository.findById(paidByUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payer not found"));

        // 9. Validate payer is a project member
        if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                projectId, paidByUserId)) {
            throw new IllegalArgumentException(
                    "Payer is not a member of this project"
            );
        }

        // 10. Validate payer is a participant
        if (!participantUserIds.contains(paidByUserId)) {
            throw new IllegalArgumentException(
                    "Payer must be a participant of this transaction"
            );
        }

        // 11. Validate all participants are project members
        for (Long participantUserId : participantUserIds) {
            if (!projectMemberRepository.existsByProject_IdAndUser_Id(
                    projectId, participantUserId)) {
                throw new IllegalArgumentException(
                        "Participant is not a member of this project"
                );
            }
        }

        // 12. Find and validate category
        Category category = null;

        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Category not found"));

            if (category.getUser() != null
                    && !category.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException(
                        "You cannot use this category"
                );
            }

            if (category.getType() != CategoryType.EXPENSE) {
                throw new IllegalArgumentException(
                        "Category must be an EXPENSE category"
                );
            }
        }

        // 13. Validate occurredAt
        if (occurredAt == null) {
            throw new IllegalArgumentException(
                    "Transaction date is required"
            );
        }

        // 14. Calculate equal share amount
        BigDecimal shareAmount = amount.divide(
                BigDecimal.valueOf(participantUserIds.size()),
                2,
                RoundingMode.HALF_UP
        );

        // 15. Create Transaction
        Transaction transaction = new Transaction(
                type,
                amount,
                currency,
                description,
                user,
                null,
                paidBy,
                project,
                category,
                occurredAt
        );

        Transaction savedTransaction = transactionRepository.save(transaction);

        // 16. Create TransactionSplit records
        List<TransactionSplit> splits = new ArrayList<>();

        for (Long participantUserId : participantUserIds) {

            User participant = userRepository.findById(participantUserId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Participant not found"));

            TransactionSplit split = new TransactionSplit(
                    savedTransaction,
                    participant,
                    shareAmount
            );

            splits.add(split);
        }

        // 17. Save all splits
        transactionSplitRepository.saveAll(splits);

        // 18. Return transaction
        return savedTransaction;
    }
    @Transactional(readOnly = true)
    public List<Transaction> getPersonalTransactions(Long userId) {

        return transactionRepository
                .findByOwner_IdOrderByOccurredAtDesc(userId);
    }
}
