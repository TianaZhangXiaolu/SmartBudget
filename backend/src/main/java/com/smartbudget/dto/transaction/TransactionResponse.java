package com.smartbudget.dto.transaction;

import com.smartbudget.transaction.Transaction;
import com.smartbudget.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        String currency,
        String description,
        OffsetDateTime occurredAt,
        Long createdByUserId,
        Long ownerUserId,
        Long paidByUserId,
        Long projectId,
        Long categoryId,
        String categoryName
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getDescription(),
                transaction.getOccurredAt(),
                transaction.getCreatedBy().getId(),
                transaction.getOwner() != null
                        ? transaction.getOwner().getId() : null,
                transaction.getPaidBy() != null
                        ? transaction.getPaidBy().getId() : null,
                transaction.getProject() != null
                        ? transaction.getProject().getId() : null,
                transaction.getCategory() != null
                        ? transaction.getCategory().getId() : null,
                transaction.getCategory() != null
                        ? transaction.getCategory().getName() : null
        );
    }
}