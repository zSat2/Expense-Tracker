package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseReportService {
    
    private final ExpenseService expenseService;

    @Autowired
    public ExpenseReportService(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    public List<Expense> getExpensesByDateRange(LocalDateTime start, LocalDateTime end) {
        return expenseService.getExpensesByDateRange(start, end);
    }

    public BigDecimal getTotalExpenses(LocalDateTime start, LocalDateTime end) {
        return expenseService.getExpensesByDateRange(start, end)
            .stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Category, BigDecimal> getExpensesByCategory(LocalDateTime start, LocalDateTime end) {
        List<Expense> expenses = expenseService.getExpensesByDateRange(start, end);
        Map<Category, BigDecimal> categoryTotals = new HashMap<>();

        expenses.forEach(expense -> {
            categoryTotals.merge(
                expense.getCategory(),
                expense.getAmount(),
                BigDecimal::add
            );
        });

        return categoryTotals;
    }

    public List<Expense> getRecentExpenses(int limit) {
        return expenseService.getAllExpenses()
            .stream()
            .sorted((e1, e2) -> e2.getDate().compareTo(e1.getDate()))
            .limit(limit)
            .collect(Collectors.toList());
    }

    public Map<Category, BigDecimal> getCategoryPercentages(LocalDateTime start, LocalDateTime end) {
        Map<Category, BigDecimal> totals = getExpensesByCategory(start, end);
        BigDecimal grandTotal = totals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<Category, BigDecimal> percentages = new HashMap<>();
        if (grandTotal.compareTo(BigDecimal.ZERO) > 0) {
            totals.forEach((category, amount) -> {
                BigDecimal percentage = amount.multiply(new BigDecimal("100")).divide(grandTotal, 2, java.math.RoundingMode.HALF_UP);
                percentages.put(category, percentage);
            });
        }
        
        return percentages;
    }
}