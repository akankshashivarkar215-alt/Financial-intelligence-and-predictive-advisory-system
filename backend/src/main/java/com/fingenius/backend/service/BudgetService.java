package com.fingenius.backend.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Budget;
import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.repository.BudgetRepository;
import com.fingenius.backend.repository.ExpenseRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
    }

    // Add new budget
    public Budget addBudget(String email, String category, Double amount) {

        Budget budget = new Budget();
        budget.setEmail(email);
        budget.setCategory(category);
        budget.setAmount(amount);

        return budgetRepository.save(budget);
    }

    // Get all budgets for user
    public List<Budget> getBudgets(String email) {
        return budgetRepository.findByEmail(email);
    }

    // Delete budget
    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }

    public boolean isOverBudget(String email) {
        return false;
    }

    // NEW: Budget vs Expense Report
    public List<Map<String, Object>> getBudgetReport() {

        List<Budget> budgets = budgetRepository.findAll();
        List<Expense> expenses = expenseRepository.findAll();

        Map<String, Double> expenseTotals = new HashMap<>();

        for (Expense expense : expenses) {
            String category = expense.getCategory();

            expenseTotals.put(
                    category,
                    expenseTotals.getOrDefault(category, 0.0) + expense.getAmount());
        }

        List<Map<String, Object>> report = new ArrayList<>();

        for (Budget budget : budgets) {

            double spent = expenseTotals.getOrDefault(
                    budget.getCategory(),
                    0.0);

            Map<String, Object> row = new HashMap<>();
            row.put("category", budget.getCategory());
            row.put("budget", budget.getAmount());
            row.put("expense", spent);
            row.put("difference", budget.getAmount() - spent);

            report.add(row);
        }

        return report;
    }
}