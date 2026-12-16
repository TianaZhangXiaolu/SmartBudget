
package com.smartbudget.controller;


import com.smartbudget.project.Project;
import com.smartbudget.transaction.Transaction;
import com.smartbudget.controller.TransactionController;
import com.smartbudget.transaction.TransactionService;
import com.smartbudget.transaction.TransactionType;
import com.smartbudget.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private User currentUser;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        currentUser = mock(User.class);
        when(currentUser.getId()).thenReturn(1L);

        auth = new UsernamePasswordAuthenticationToken(
                currentUser,
                null,
                List.of()
        );
    }

    private Transaction mockTransaction(
            BigDecimal amount,
            boolean projectTransaction
    ) {
        Transaction transaction = mock(Transaction.class);

        when(transaction.getId()).thenReturn(10L);
        when(transaction.getType()).thenReturn(TransactionType.EXPENSE);
        when(transaction.getAmount()).thenReturn(amount);
        when(transaction.getCurrency()).thenReturn("EUR");
        when(transaction.getDescription()).thenReturn(
                projectTransaction ? "Dinner" : "Groceries"
        );

        when(transaction.getOccurredAt()).thenReturn(
                OffsetDateTime.parse("2026-12-09T12:00:00+01:00")
        );

        when(transaction.getCreatedBy()).thenReturn(currentUser);
        when(transaction.getPaidBy()).thenReturn(currentUser);
        when(transaction.getCategory()).thenReturn(null);

        if (projectTransaction) {
            Project project = mock(Project.class);
            when(project.getId()).thenReturn(1L);

            when(transaction.getOwner()).thenReturn(null);
            when(transaction.getProject()).thenReturn(project);
        } else {
            when(transaction.getOwner()).thenReturn(currentUser);
            when(transaction.getProject()).thenReturn(null);
        }

        return transaction;
    }

    @Test
    void shouldCreatePersonalTransactionSuccessfully() throws Exception {

        Transaction mockResponse =
                mockTransaction(new BigDecimal("25.50"), false);

        when(transactionService.createPersonalTransaction(
                any(TransactionType.class),
                any(BigDecimal.class),
                anyString(),
                any(),
                any(OffsetDateTime.class),
                anyLong(),
                nullable(Long.class)
        )).thenReturn(mockResponse);

        String request = """
                {
                    "type": "EXPENSE",
                    "amount": 25.50,
                    "currency": "EUR",
                    "description": "Groceries",
                    "occurredAt": "2026-12-09T12:00:00+01:00"
                }
                """;

        mockMvc.perform(post("/api/transactions/personal")
                        .principal(auth)
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value(25.50))
                .andExpect(jsonPath("$.currency").value("EUR"));

        verify(transactionService).createPersonalTransaction(
                eq(TransactionType.EXPENSE),
                eq(new BigDecimal("25.50")),
                eq("EUR"),
                eq("Groceries"),
                any(OffsetDateTime.class),
                eq(1L),
                isNull()
        );
    }

    @Test
    void shouldCreateProjectTransactionSuccessfully() throws Exception {

        Transaction mockResponse =
                mockTransaction(new BigDecimal("100.00"), true);

        when(transactionService.createProjectTransaction(
                any(TransactionType.class),
                any(BigDecimal.class),
                anyString(),
                any(),
                any(OffsetDateTime.class),
                anyLong(),
                anyLong(),
                anyLong(),
                anyList(),
                nullable(Long.class)
        )).thenReturn(mockResponse);

        String request = """
                {
                    "type": "EXPENSE",
                    "amount": 100.00,
                    "currency": "EUR",
                    "description": "Dinner",
                    "occurredAt": "2026-12-09T19:00:00+01:00",
                    "projectId": 1,
                    "paidByUserId": 1,
                    "participantUserIds": [1, 2, 3]
                }
                """;

        mockMvc.perform(post("/api/transactions/project")
                        .principal(auth)
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.projectId").value(1));

        verify(transactionService).createProjectTransaction(
                eq(TransactionType.EXPENSE),
                eq(new BigDecimal("100.00")),
                eq("EUR"),
                eq("Dinner"),
                any(OffsetDateTime.class),
                eq(1L),
                eq(1L),
                eq(1L),
                eq(List.of(1L, 2L, 3L)),
                isNull()
        );
    }

    @Test
    void shouldRejectPersonalTransactionWithNegativeAmount()
            throws Exception {

        String request = """
                {
                    "type": "EXPENSE",
                    "amount": -10.00,
                    "currency": "EUR",
                    "description": "Invalid expense",
                    "occurredAt": "2026-12-09T12:00:00+01:00"
                }
                """;

        mockMvc.perform(post("/api/transactions/personal")
                        .principal(auth)
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    @Test
    void shouldRejectProjectTransactionWithoutParticipants()
            throws Exception {

        String request = """
                {
                    "type": "EXPENSE",
                    "amount": 100.00,
                    "currency": "EUR",
                    "description": "Dinner",
                    "occurredAt": "2026-12-09T19:00:00+01:00",
                    "projectId": 1,
                    "paidByUserId": 1,
                    "participantUserIds": []
                }
                """;

        mockMvc.perform(post("/api/transactions/project")
                        .principal(auth)
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }
}
