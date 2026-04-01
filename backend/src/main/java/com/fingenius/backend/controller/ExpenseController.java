package com.fingenius.backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.service.ExpenseService;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // Add a new expense
    @PostMapping
    public Expense addExpense(@RequestBody Expense expense,
                              Authentication authentication) {
        return expenseService.addExpense(expense, authentication.getName());
    }

    // Get all expenses of logged-in user
    @GetMapping
    public List<Expense> getMyExpenses(Authentication authentication) {
        return expenseService.getUserExpenses(authentication.getName());
    }

    // Get current month total
    @GetMapping("/monthly-total")
    public double getMonthlyTotal(Authentication authentication) {
        return expenseService.getMonthlyTotal(authentication.getName());
    }

    // Get category-wise summary
    @GetMapping("/category-summary")
    public Map<String, Double> getCategorySummary(Authentication authentication) {
        return expenseService.getCategorySummary(authentication.getName());
    }

    // Get overall summary
    @GetMapping("/summary")
    public Map<String, Object> getSummary(Authentication authentication) {
        String email = authentication.getName();
        double totalExpenses = expenseService.getTotalExpenses(email);
        Map<String, Object> response = new HashMap<>();
        response.put("totalExpenses", totalExpenses);
        return response;
    }

    // Update an expense
    @PutMapping("/{id}")
    public Expense updateExpense(@PathVariable Long id,
                                 @RequestBody Expense expense,
                                 Authentication authentication) {
        return expenseService.updateExpense(id, expense, authentication.getName());
    }

    // Delete an expense
    @DeleteMapping("/{id}")
    public Map<String, String> deleteExpense(@PathVariable Long id,
                                             Authentication authentication) {
        expenseService.deleteExpense(id, authentication.getName());
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense deleted successfully");
        return response;
    }
    @GetMapping("/daily-trend")
public List<Map<String, Object>> getDailyTrend(Authentication authentication) {

    String email = authentication.getName();

    return expenseService.getDailySpending(email);
}
@GetMapping("/monthly-chart")
public Map<String, Double> getMonthlyChart(Authentication authentication) {
    return expenseService.getMonthlyExpenses(authentication.getName());
}
}