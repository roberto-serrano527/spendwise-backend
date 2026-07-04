package com.spendwise.repository;

import com.spendwise.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    /**
     * Paginated expenses for a user, ordered by date descending.
     * The @SQLRestriction on Expense automatically filters soft-deleted rows.
     */
    Page<Expense> findByUserIdOrderByExpenseDateDesc(UUID userId, Pageable pageable);

    /**
     * Expenses within a date range for a user.
     */
    List<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
            UUID userId, LocalDate startDate, LocalDate endDate);

    /**
     * Total spent in a date range.
     */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate);

    /**
     * Spending grouped by category for pie charts.
     */
    @Query("""
        SELECT c.name, c.icon, c.color, COALESCE(SUM(e.amount), 0)
        FROM Expense e JOIN e.category c
        WHERE e.user.id = :userId AND e.expenseDate BETWEEN :startDate AND :endDate
        GROUP BY c.id, c.name, c.icon, c.color
        ORDER BY SUM(e.amount) DESC
    """)
    List<Object[]> sumByCategory(UUID userId, LocalDate startDate, LocalDate endDate);

    /**
     * Daily spending totals for area/line charts.
     */
    @Query("""
        SELECT e.expenseDate, COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user.id = :userId AND e.expenseDate BETWEEN :startDate AND :endDate
        GROUP BY e.expenseDate
        ORDER BY e.expenseDate ASC
    """)
    List<Object[]> sumByDay(UUID userId, LocalDate startDate, LocalDate endDate);

    /**
     * Count of expenses in a date range (for KPIs).
     */
    long countByUserIdAndExpenseDateBetween(UUID userId, LocalDate startDate, LocalDate endDate);
}
