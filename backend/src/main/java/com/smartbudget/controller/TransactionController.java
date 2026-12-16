
package com.smartbudget.controller;

import com.smartbudget.dto.transaction.CreateProjectTransactionRequest;
import com.smartbudget.dto.transaction.CreateTransactionRequest;
import com.smartbudget.dto.transaction.TransactionResponse;
import com.smartbudget.transaction.Transaction;
import com.smartbudget.transaction.TransactionService;
import com.smartbudget.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Create personal income or expense
    @PostMapping("/personal")
    public ResponseEntity<TransactionResponse> createPersonalTransaction(
            @Valid @RequestBody CreateTransactionRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        Transaction transaction =
                transactionService.createPersonalTransaction(
                        request.type(),
                        request.amount(),
                        request.currency(),
                        request.description(),
                        request.occurredAt(),
                        currentUser.getId(),
                        request.categoryId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TransactionResponse.from(transaction));
    }

    // Create project expense
    @PostMapping("/project")
    public ResponseEntity<TransactionResponse> createProjectTransaction(
            @Valid @RequestBody CreateProjectTransactionRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        Transaction transaction =
                transactionService.createProjectTransaction(
                        request.type(),
                        request.amount(),
                        request.currency(),
                        request.description(),
                        request.occurredAt(),
                        request.projectId(),
                        currentUser.getId(),
                        request.paidByUserId(),
                        request.participantUserIds(),
                        request.categoryId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TransactionResponse.from(transaction));
    }
    @GetMapping("/personal")
    public ResponseEntity<List<TransactionResponse>> getPersonalTransactions(
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<TransactionResponse> transactions =
                transactionService.getPersonalTransactions(currentUser.getId())
                        .stream()
                        .map(TransactionResponse::from)
                        .toList();

        return ResponseEntity.ok(transactions);
    }
}
