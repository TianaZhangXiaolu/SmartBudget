package com.smartbudget.dto.dashboard;

import com.smartbudget.dashboard.CategorySummaryResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        BigDecimal savingsRate,
        List<CategorySummaryResponse> incomeByCategory,
        List<CategorySummaryResponse> expensesByCategory
) {}