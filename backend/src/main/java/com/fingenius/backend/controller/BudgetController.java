package com.fingenius.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.entity.Budget;
import com.fingenius.backend.service.BudgetService;

@RestController
@RequestMapping("/api/budget")
@CrossOrigin(origins = "*")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    public Budget addBudget(
            @RequestParam String category,
            @RequestParam Double amount,
            Authentication authentication) {

        String email = authentication.getName();
        return budgetService.addBudget(email, category, amount);
    }

    @GetMapping
    public List<Budget> getBudgets(Authentication authentication) {

        String email = authentication.getName();
        return budgetService.getBudgets(email);
    }

    @DeleteMapping("/{id}")
    public String deleteBudget(@PathVariable Long id) {

        budgetService.deleteBudget(id);
        return "Deleted successfully";
    }

    // NEW REPORT ENDPOINT
    @GetMapping("/report")
public List<Map<String, Object>> getBudgetReport() {
    return budgetService.getBudgetReport();
}
}