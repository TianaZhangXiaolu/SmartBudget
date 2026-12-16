package com.smartbudget.repository;

import com.smartbudget.transaction.Transaction;
import com.smartbudget.transaction.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByOwner_IdOrderByOccurredAtDesc(Long userId);
    List<Transaction> findByOwner_IdAndTypeOrderByOccurredAtDesc(Long userId, TransactionType type);
    List<Transaction> findByProject_IdOrderByOccurredAtDesc(Long projectId);
    List<Transaction> findByProject_IdAndTypeOrderByOccurredAtDesc(Long projectId, TransactionType type);
    List<Transaction> findByCreatedBy_IdOrderByOccurredAtDesc(Long userId);
    List<Transaction> findByOwner_IdAndTypeAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAtDesc(
            Long userId,
            TransactionType type,
            OffsetDateTime start,
            OffsetDateTime end
    );

}
