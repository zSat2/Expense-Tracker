package com.expensetracker.service;

import com.expensetracker.model.Expense;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ExpenseService {
    List<Expense> getAllExpenses();
    Optional<Expense> getExpenseById(Long id);
    Expense saveExpense(Expense expense);
    void deleteExpense(Long id);
    List<Expense> getExpensesByDateRange(LocalDateTime start, LocalDateTime end);
    List<Expense> getExpensesByCategory(Long categoryId);
}