package com.fingenius.backend.service;

import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class AIAdviceService {

    private final ExpenseService expenseService;
    private final BudgetService budgetService;

    public AIAdviceService(ExpenseService expenseService,
                           BudgetService budgetService) {
        this.expenseService = expenseService;
        this.budgetService = budgetService;
    }

    public String generateAdvice(String email, String message) {

        double total = expenseService.getMonthlyTotal(email);
        double lastMonthTotal = expenseService.getLastMonthTotal(email);
        Map<String, Double> categoryMap =
                expenseService.getCategorySummary(email);

        StringBuilder advice = new StringBuilder();

        if (message != null) {
            String msg = message.toLowerCase();

            // Show total expenses
            if (msg.contains("expense") || msg.contains("spend")) {
                return "Your total expenses this month are ₹" + total;
            }

            // Monthly comparison
            if (msg.contains("compare") || msg.contains("last month")) {
                return "This month: ₹" + total +
                       " | Last month: ₹" + lastMonthTotal;
            }

            // Risk score
            if (msg.contains("risk")) {
                double riskScore = calculateRiskScore(
                        total,
                        lastMonthTotal,
                        budgetService.isOverBudget(email)
                );
                return "Your Financial Risk Score is "
                        + (int) riskScore + "/100.";
            }
        }

        // If no expenses
        if (total == 0) {
            return "You have no expenses recorded this month.";
        }

        // Budget Check
        if (budgetService.isOverBudget(email)) {
            advice.append("⚠ You have exceeded your monthly budget. ");
        }

        // Category High Spending Detection
        categoryMap.forEach((category, amount) -> {

            double percentage = (amount / total) * 100;

            if (percentage > 40) {
                advice.append("High spending detected in ")
                        .append(category)
                        .append(". Try reducing expenses in this category. ");
            }
        });

        // Monthly Comparison Logic
        if (lastMonthTotal > 0) {
            if (total > lastMonthTotal) {
                advice.append("Your spending increased compared to last month. ");
            } else {
                advice.append("Good job! You reduced spending compared to last month. ");
            }
        }

        // Risk Score
        double riskScore = calculateRiskScore(
                total,
                lastMonthTotal,
                budgetService.isOverBudget(email)
        );

        advice.append("Your Financial Risk Score is ")
                .append((int) riskScore)
                .append("/100. ");

        // Anomaly Detection
        if (lastMonthTotal > 0 && total > (lastMonthTotal * 1.5)) {
            advice.append("⚠ Unusual spending spike detected this month. ");
        }

        if (advice.length() == 0) {
            return "✅ Your spending pattern looks healthy this month!";
        }

        return advice.toString();
    }

    // Risk Calculation Logic
    private double calculateRiskScore(double current,
                                      double lastMonth,
                                      boolean overBudget) {

        double score = 20; // base safe score

        if (overBudget) score += 30;

        if (lastMonth > 0 && current > lastMonth) {
            score += 20;
        }

        if (current > 50000) {
            score += 20;
        }

        return Math.min(score, 100);
    }
    // ---------------- Financial Intelligence ----------------
public Map<String, String> getFinancialInsights(String email) {

    double currentMonth = expenseService.getMonthlyTotal(email);
    double lastMonth = expenseService.getLastMonthTotal(email);

    Map<String, Double> categoryMap =
            expenseService.getCategorySummary(email);

    String insight = "Your spending pattern looks healthy.";
    String warning = "Your spending is under control.";
    String recommendation = "Keep tracking your expenses regularly.";
    String prediction;

    // -------- Prediction --------
    double predictedNextMonth;

    if (lastMonth > 0) {
        predictedNextMonth = (currentMonth + lastMonth) / 2;
    } else {
        predictedNextMonth = currentMonth * 1.1;
    }

    prediction = "Next month expense: ₹" + Math.round(predictedNextMonth);

    // -------- AI Insight --------
    if (!categoryMap.isEmpty()) {

        String topCategory = categoryMap.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();

        insight = "Highest spending category: " + topCategory;
    }

    // -------- Warning --------
    if (lastMonth > 0 && currentMonth > lastMonth * 1.3) {
        warning = "⚠ Spending increased compared to last month.";
    }

    if (currentMonth > 10000) {
        recommendation = "Consider reducing unnecessary expenses to increase savings.";
    }

    return Map.of(
            "insight", insight,
            "prediction", prediction,
            "warning", warning,
            "recommendation", recommendation
    );
}
}