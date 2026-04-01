package com.fingenius.backend.service;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.repository.ExpenseRepository;

@Service
public class ReportsService {

    private final ExpenseRepository expenseRepository;
    private final PredictionService predictionService; // ✅ reuse

    public ReportsService(
            ExpenseRepository expenseRepository,
            PredictionService predictionService
    ) {
        this.expenseRepository = expenseRepository;
        this.predictionService = predictionService;
    }

    // ✅ Current Month Total (USER BASED)
    public double getCurrentMonthTotal(String email) {

        LocalDate now = LocalDate.now();

        return expenseRepository.findByUserEmailIgnoreCase(email)
                .stream()
                .filter(e -> e.getDate() != null &&
                        e.getDate().getMonthValue() == now.getMonthValue() &&
                        e.getDate().getYear() == now.getYear())
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    // ✅ Category Summary (USER BASED)
    public Map<String, Double> getCategorySummary(String email) {

        return expenseRepository.findByUserEmailIgnoreCase(email)
                .stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    // ✅ SAME prediction as Dashboard
    public double predictNextMonth(String email) {
        return predictionService.predictNextMonth(email); // 🔥 SAME LOGIC
    }

    // ✅ Overspending Detection
    public String detectOverspending(String email) {

        double current = getCurrentMonthTotal(email);
        double predicted = predictNextMonth(email);

        if (predicted == 0) return "No enough data";

        if (current > predicted * 1.25) {
            return "⚠ You are overspending compared to past trends.";
        } else {
            return "✅ Your spending is under control.";
        }
    }

    // ✅ NEW: AI Recommendation
    public String getRecommendation(String email) {

        double current = getCurrentMonthTotal(email);
        double predicted = predictNextMonth(email);

        if (predicted == 0) {
            return "Start tracking expenses to get insights.";
        }

        if (current > predicted) {
            return "Reduce unnecessary spending like food & shopping.";
        }

        if (current < predicted * 0.7) {
            return "Great! You are saving well. Consider investing.";
        }

        return "Your spending is balanced. Keep it consistent.";
    }
}