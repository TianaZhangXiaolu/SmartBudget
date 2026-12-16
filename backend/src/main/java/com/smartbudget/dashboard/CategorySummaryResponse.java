package com.smartbudget.dashboard;

import java.math.BigDecimal;

public record CategorySummaryResponse(
        String categoryName,
        BigDecimal amount,
        BigDecimal percentage
) {}