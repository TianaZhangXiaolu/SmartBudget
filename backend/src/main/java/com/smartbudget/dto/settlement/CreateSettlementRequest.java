package com.smartbudget.dto.settlement;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreateSettlementRequest(

        @NotNull
        Long toUserId,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        OffsetDateTime settledAt,

        @Size(max = 255)
        String note
) {}