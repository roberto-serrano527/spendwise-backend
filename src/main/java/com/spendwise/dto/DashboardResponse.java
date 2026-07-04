package com.spendwise.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal totalSpentThisMonth,
        BigDecimal totalSpentLastMonth,
        long transactionCount,
        BigDecimal dailyAverage,
        List<CategoryBreakdown> categoryBreakdown,
        List<DailySpending> dailySpending
) {
    public record CategoryBreakdown(
            String name,
            String icon,
            String color,
            BigDecimal amount
    ) {
    }

    public record DailySpending(
            String date,
            BigDecimal amount
    ) {
    }
}
