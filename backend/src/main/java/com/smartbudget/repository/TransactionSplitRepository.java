package com.smartbudget.repository;

import com.smartbudget.transactionsplit.TransactionSplit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionSplitRepository extends JpaRepository<TransactionSplit, Long> {
    List<TransactionSplit> findByTransaction_Id(Long transactionId);
    List<TransactionSplit> findByUser_Id(Long userId);
    Optional<TransactionSplit> findByTransaction_IdAndUser_Id(Long transactionId, Long userId);
    boolean existsByTransaction_IdAndUser_Id(Long transactionId, Long userId);


    void deleteByTransaction_Id(Long transactionId);
}
