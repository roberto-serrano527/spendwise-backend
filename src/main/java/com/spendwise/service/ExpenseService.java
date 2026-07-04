package com.spendwise.service;

import com.spendwise.dto.*;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.model.Category;
import com.spendwise.model.Expense;
import com.spendwise.model.ExpenseSource;
import com.spendwise.model.User;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.ExpenseRepository;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public ExpenseResponse createExpense(UUID userId, ExpenseRequest request) {
        return createExpense(userId, request, ExpenseSource.WEB);
    }

    @Transactional
    public ExpenseResponse createExpense(UUID userId, ExpenseRequest request, ExpenseSource source) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Category category = null;
        if (request.categoryId() != null) {
            category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
        }

        Expense expense = Expense.builder()
                .user(user)
                .category(category)
                .amount(request.amount())
                .description(request.description())
                .expenseDate(request.expenseDate() != null ? request.expenseDate() : LocalDate.now())
                .source(source)
                .build();

        expense = expenseRepository.save(expense);
        return toExpenseResponse(expense);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpenses(UUID userId, Pageable pageable) {
        return expenseRepository.findByUserIdOrderByExpenseDateDesc(userId, pageable)
                .map(this::toExpenseResponse);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByDateRange(UUID userId, LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(userId, startDate, endDate)
                .stream()
                .map(this::toExpenseResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(UUID userId, UUID expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto no encontrado"));

        if (!expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Gasto no encontrado");
        }

        return toExpenseResponse(expense);
    }

    @Transactional
    public ExpenseResponse updateExpense(UUID userId, UUID expenseId, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto no encontrado"));

        if (!expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Gasto no encontrado");
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
            expense.setCategory(category);
        }

        expense.setAmount(request.amount());
        expense.setDescription(request.description());
        if (request.expenseDate() != null) {
            expense.setExpenseDate(request.expenseDate());
        }

        expense = expenseRepository.save(expense);
        return toExpenseResponse(expense);
    }

    @Transactional
    public void deleteExpense(UUID userId, UUID expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto no encontrado"));

        if (!expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Gasto no encontrado");
        }

        expense.softDelete();
        expenseRepository.save(expense);
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID userId) {
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        LocalDate startOfLastMonth = startOfMonth.minusMonths(1);
        LocalDate endOfLastMonth = startOfMonth.minusDays(1);

        BigDecimal totalThisMonth = expenseRepository.sumAmountByUserIdAndDateRange(userId, startOfMonth, endOfMonth);
        BigDecimal totalLastMonth = expenseRepository.sumAmountByUserIdAndDateRange(userId, startOfLastMonth, endOfLastMonth);
        long transactionCount = expenseRepository.countByUserIdAndExpenseDateBetween(userId, startOfMonth, endOfMonth);

        int daysSoFar = now.getDayOfMonth();
        BigDecimal dailyAverage = daysSoFar > 0
                ? totalThisMonth.divide(BigDecimal.valueOf(daysSoFar), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<DashboardResponse.CategoryBreakdown> categoryBreakdown =
                expenseRepository.sumByCategory(userId, startOfMonth, endOfMonth).stream()
                        .map(row -> new DashboardResponse.CategoryBreakdown(
                                (String) row[0],
                                (String) row[1],
                                (String) row[2],
                                (BigDecimal) row[3]
                        ))
                        .toList();

        List<DashboardResponse.DailySpending> dailySpending =
                expenseRepository.sumByDay(userId, startOfMonth, endOfMonth).stream()
                        .map(row -> new DashboardResponse.DailySpending(
                                ((LocalDate) row[0]).format(DateTimeFormatter.ISO_LOCAL_DATE),
                                (BigDecimal) row[1]
                        ))
                        .toList();

        return new DashboardResponse(
                totalThisMonth,
                totalLastMonth,
                transactionCount,
                dailyAverage,
                categoryBreakdown,
                dailySpending
        );
    }

    private ExpenseResponse toExpenseResponse(Expense expense) {
        CategoryResponse categoryResponse = null;
        if (expense.getCategory() != null) {
            Category cat = expense.getCategory();
            categoryResponse = new CategoryResponse(
                    cat.getId(), cat.getName(), cat.getIcon(), cat.getColor(), cat.getIsSystem()
            );
        }

        return new ExpenseResponse(
                expense.getId(),
                expense.getAmount(),
                expense.getDescription(),
                expense.getExpenseDate(),
                expense.getSource().name(),
                categoryResponse,
                expense.getCreatedAt()
        );
    }
}
