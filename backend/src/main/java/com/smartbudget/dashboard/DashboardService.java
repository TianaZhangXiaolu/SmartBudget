package com.smartbudget.dashboard;
import com.smartbudget.dto.dashboard.DashboardResponse;
import com.smartbudget.repository.TransactionRepository;
import com.smartbudget.transaction.Transaction;
import com.smartbudget.transaction.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;

    public DashboardService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    private OffsetDateTime getStartDate(DashboardPeriod period) {
        LocalDate today = LocalDate.now();

        return switch (period) {
            case WEEK -> today.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
            ).atStartOfDay().atOffset(ZoneOffset.UTC);

            case MONTH -> today.withDayOfMonth(1)
                    .atStartOfDay().atOffset(ZoneOffset.UTC);

            case YEAR -> today.withDayOfYear(1)
                    .atStartOfDay().atOffset(ZoneOffset.UTC);
        };
    }

    private OffsetDateTime getEndDate(DashboardPeriod period) {
        LocalDate today = LocalDate.now();

        return switch (period) {
            case WEEK -> today.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
            ).plusWeeks(1).atStartOfDay().atOffset(ZoneOffset.UTC);

            case MONTH -> today.withDayOfMonth(1)
                    .plusMonths(1).atStartOfDay().atOffset(ZoneOffset.UTC);

            case YEAR -> today.withDayOfYear(1)
                    .plusYears(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        };
    }

    public DashboardResponse getDashboard(
            Long userId,
            DashboardPeriod period
    ) {
        OffsetDateTime start = getStartDate(period);
        OffsetDateTime end = getEndDate(period);

        // Query income transactions
        List<Transaction> incomes =
                transactionRepository
                        .findByOwner_IdAndTypeAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAtDesc(
                                userId,
                                TransactionType.INCOME,
                                start,
                                end
                        );

        // Query expense transactions
        List<Transaction> expenses =
                transactionRepository
                        .findByOwner_IdAndTypeAndOccurredAtGreaterThanEqualAndOccurredAtLessThanOrderByOccurredAtDesc(
                                userId,
                                TransactionType.EXPENSE,
                                start,
                                end
                        );

        // Calculate total income
        BigDecimal totalIncome = incomes.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate total expenses
        BigDecimal totalExpenses = expenses.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate balance
        BigDecimal balance = totalIncome.subtract(totalExpenses);

        // Calculate savings rate
        BigDecimal savingsRate = BigDecimal.ZERO;

        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = balance
                    .divide(totalIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        List<CategorySummaryResponse> incomeByCategory =
                calculateCategorySummary(incomes, totalIncome);

        List<CategorySummaryResponse> expensesByCategory =
                calculateCategorySummary(expenses, totalExpenses);

        return new DashboardResponse(
                totalIncome,
                totalExpenses,
                balance,
                savingsRate,
                incomeByCategory,
                expensesByCategory
        );
    }

    private List<CategorySummaryResponse> calculateCategorySummary(
            List<Transaction> transactions,
            BigDecimal totalAmount
    ) {
        Map<String, BigDecimal> categoryTotals = transactions.stream()
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory() == null
                                ? "Uncategorized"
                                : transaction.getCategory().getName(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add
                        )
                ));

        return categoryTotals.entrySet().stream()
                .map(entry -> {
                    BigDecimal percentage = BigDecimal.ZERO;

                    if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                        percentage = entry.getValue()
                                .multiply(BigDecimal.valueOf(100))
                                .divide(totalAmount, 2, RoundingMode.HALF_UP);
                    }

                    return new CategorySummaryResponse(
                            entry.getKey(),
                            entry.getValue(),
                            percentage
                    );
                })
                .sorted((a, b) -> b.amount().compareTo(a.amount()))
                .toList();
    }

}