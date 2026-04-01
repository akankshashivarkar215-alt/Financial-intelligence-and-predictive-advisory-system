package com.fingenius.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.service.AIAdviceService;
import com.fingenius.backend.service.ExpenseService;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

    private final ExpenseService expenseService;
    private final AIAdviceService aiAdviceService; // ✅ ADDED

    public AiController(ExpenseService expenseService,
                        AIAdviceService aiAdviceService) { // ✅ ADDED
        this.expenseService = expenseService;
        this.aiAdviceService = aiAdviceService; // ✅ ADDED
    }

    @GetMapping("/insights")
    public Map<String, String> getInsights(Authentication authentication) {

        Map<String, String> response = new HashMap<>();

        try {

            // 🔐 Check authentication
            if (authentication == null) {
                response.put("insight", "User not authenticated properly.");
                return response;
            }

            String email = authentication.getName();

            double monthlyTotal = expenseService.getMonthlyTotal(email);

            if (monthlyTotal > 20000) {

                response.put("insight",
                    "⚠ High Spending Alert!\n\n" +
                    "Your total expenses this month are ₹" + monthlyTotal +
                    ", which is significantly higher than recommended.\n\n" +
                    "Suggestions:\n" +
                    "• Review non-essential expenses like dining, shopping, or subscriptions.\n" +
                    "• Set a strict weekly spending limit.\n" +
                    "• Track daily expenses to avoid overspending.\n\n" +
                    "Taking action now can help you avoid financial stress later."
                );

            } else if (monthlyTotal > 10000) {

                response.put("insight",
                    "👍 Moderate Spending Overview\n\n" +
                    "Your total monthly spending is ₹" + monthlyTotal + ".\n\n" +
                    "You're managing your expenses reasonably well, but there is still room for improvement.\n\n" +
                    "Suggestions:\n" +
                    "• Identify categories where you can cut small amounts.\n" +
                    "• Start saving at least 20% of your income.\n" +
                    "• Plan a monthly budget and stick to it.\n\n" +
                    "Consistent tracking will help you build stronger financial discipline."
                );

            } else {

                response.put("insight",
                    "🎉 Excellent Financial Control!\n\n" +
                    "Your total monthly expenses are ₹" + monthlyTotal + ".\n\n" +
                    "You are maintaining very good control over your spending.\n\n" +
                    "Suggestions:\n" +
                    "• Continue following your budget plan.\n" +
                    "• Consider investing your extra savings.\n" +
                    "• Build an emergency fund if not already done.\n\n" +
                    "Great job! Keep up the smart financial habits."
                );
            }

        } catch (Exception e) {
            response.put("insight", "AI insight could not be generated.");
        }

        return response;
    }

    @GetMapping("/financial-intelligence")
public Map<String, String> getFinancialInsights(Authentication authentication) {

    String email = authentication.getName();
    return aiAdviceService.getFinancialInsights(email);
}
}