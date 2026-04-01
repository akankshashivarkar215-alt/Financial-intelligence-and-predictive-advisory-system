package com.fingenius.backend.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.repository.ExpenseRepository;

@Service
public class MonthlyChartService {

    private final ExpenseRepository expenseRepository;

    public MonthlyChartService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Map<String, Double> getMonthlyChart(String email) {

        // FIX: case-insensitive email search
        List<Expense> expenses = expenseRepository.findByUserEmailIgnoreCase(email);

        Map<String, Double> monthlyData = new HashMap<>();

        for (Expense e : expenses) {

            // safety check
            if (e.getDate() == null) {
                continue;
            }

            // convert month to JAN, FEB, MAR format
            String month = e.getDate().getMonth().name().substring(0, 3);

            monthlyData.put(
                month,
                monthlyData.getOrDefault(month, 0.0) + e.getAmount()
            );
        }

        return monthlyData;
    }
}