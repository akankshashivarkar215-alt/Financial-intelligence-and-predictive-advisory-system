package com.fingenius.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime; // ✅ ADDED
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.repository.ExpenseRepository;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getUserExpenses(String email) {

        List<Expense> expenses = expenseRepository.findByUserEmailIgnoreCase(email);

        return expenses.stream()
                .filter(e -> e.getDate() != null) // ✅ SAFE CHECK (prevents crash)
                .sorted((a, b) -> b.getDate().compareTo(a.getDate())) // latest first
                .collect(Collectors.toList());
    }

    // Current month total
    public double getMonthlyTotal(String email) {
        LocalDate now = LocalDate.now();
        return expenseRepository.findByUserEmailIgnoreCase(email)
                .stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonthValue() == now.getMonthValue() &&
                        e.getDate().getYear() == now.getYear())
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    // Last month total
    public double getLastMonthTotal(String email) {
        LocalDate now = LocalDate.now();
        LocalDate lastMonth = now.minusMonths(1);
        return expenseRepository.findByUserEmailIgnoreCase(email)
                .stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonthValue() == lastMonth.getMonthValue() &&
                        e.getDate().getYear() == lastMonth.getYear())
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    // Category summary
    public Map<String, Double> getCategorySummary(String email) {
        LocalDate now = LocalDate.now();
        return expenseRepository.findByUserEmailIgnoreCase(email)
                .stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonthValue() == now.getMonthValue() &&
                        e.getDate().getYear() == now.getYear())
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    // Overall total
    public double getTotalExpenses(String email) {
        Double total = expenseRepository.sumByUserEmailIgnoreCase(email);
        return total != null ? total : 0.0;
    }

    public Expense addExpense(Expense expense, String email) {

        expense.setUserEmail(email.toLowerCase());

        // ✅ FIXED (IMPORTANT)
        expense.setDate(LocalDateTime.now());

        // 🔥 SAFE DEFAULT VALUES
        if (expense.getPaymentMethod() == null) {
            expense.setPaymentMethod("cash");
        }

        if (expense.getType() == null) {
            expense.setType("expense");
        }

        if (expense.getStatus() == null) {
            expense.setStatus("success");
        }

        return expenseRepository.save(expense);
    }

    // ------------------- Update an expense -------------------
    public Expense updateExpense(Long id, Expense updatedExpense, String email) {

        Expense existing = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id " + id));

        if (!existing.getUserEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("Unauthorized to update this expense");
        }

        existing.setAmount(updatedExpense.getAmount());
        existing.setCategory(updatedExpense.getCategory());
        existing.setDate(updatedExpense.getDate() != null ? updatedExpense.getDate() : existing.getDate());

        return expenseRepository.save(existing);
    }

    // ------------------- Delete an expense -------------------
    public void deleteExpense(Long id, String email) {

        Expense existing = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found with id " + id));

        if (!existing.getUserEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("Unauthorized to delete this expense");
        }

        expenseRepository.delete(existing);
    }

    // ------------------- Daily spending trend -------------------
    public List<Map<String, Object>> getDailySpending(String email) {

        LocalDate now = LocalDate.now();

        Map<Integer, Double> dailyTotals = expenseRepository
                .findByUserEmailIgnoreCase(email)
                .stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonthValue() == now.getMonthValue() &&
                        e.getDate().getYear() == now.getYear())
                .collect(Collectors.groupingBy(
                        e -> e.getDate().getDayOfMonth(),
                        Collectors.summingDouble(Expense::getAmount)
                ));

        List<Map<String, Object>> result = new ArrayList<>();

        int today = now.getDayOfMonth();

        for (int i = 1; i <= today; i++) {

            Map<String, Object> data = new HashMap<>();
            data.put("day", i);
            data.put("amount", dailyTotals.getOrDefault(i, 0.0));

            result.add(data);
        }

        return result;
    }
    // ------------------- Monthly chart data (NEW) -------------------
public Map<String, Double> getMonthlyExpenses(String email) {

    Map<Integer, Double> monthlyTotals = expenseRepository
            .findByUserEmailIgnoreCase(email)
            .stream()
            .filter(e -> e.getDate() != null)
            .collect(Collectors.groupingBy(
                    e -> e.getDate().getMonthValue(),
                    Collectors.summingDouble(Expense::getAmount)
            ));

    Map<String, Double> result = new HashMap<>();

    String[] months = {
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    for (int i = 1; i <= 12; i++) {
        result.put(months[i - 1], monthlyTotals.getOrDefault(i, 0.0));
    }

    return result;
}
}