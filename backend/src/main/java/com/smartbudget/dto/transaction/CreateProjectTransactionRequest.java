package com.smartbudget.dto.transaction;

import com.smartbudget.transaction.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record CreateProjectTransactionRequest(

        @NotNull
        TransactionType type,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @Size(max = 255)
        String description,

        @NotNull
        OffsetDateTime occurredAt,

        @NotNull
        Long projectId,

        @NotNull
        Long paidByUserId,

        @NotEmpty
        List<@NotNull Long> participantUserIds,

        Long categoryId

) {}