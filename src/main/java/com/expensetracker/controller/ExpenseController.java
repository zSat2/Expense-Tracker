package com.expensetracker.controller;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.service.CategoryService;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class ExpenseController {
    
    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    @Autowired
    public ExpenseController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
        initializeDefaultCategories();
    }

    private void initializeDefaultCategories() {
        String[] defaultCategories = {"Food", "Transportation", "Bills", "Entertainment", "Shopping", "Others"};
        for (String categoryName : defaultCategories) {
            if (categoryService.findByName(categoryName).isEmpty()) {
                Category category = new Category();
                category.setName(categoryName);
                categoryService.saveCategory(category);
            }
        }
    }

    // Expense operations
    public List<Expense> getAllExpenses() {
        return expenseService.getAllExpenses();
    }

    public Expense saveExpense(Expense expense) {
        return expenseService.saveExpense(expense);
    }

    public void deleteExpense(Long id) {
        expenseService.deleteExpense(id);
    }

    public List<Expense> getExpensesByDateRange(LocalDateTime start, LocalDateTime end) {
        return expenseService.getExpensesByDateRange(start, end);
    }

    // Category operations
    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }

    public Category saveCategory(Category category) {
        return categoryService.saveCategory(category);
    }

    public void deleteCategory(Long id) {
        categoryService.deleteCategory(id);
    }
}