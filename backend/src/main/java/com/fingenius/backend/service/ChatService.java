package com.fingenius.backend.service;

import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final AIAdviceService aiAdviceService;
    private final ExpenseService expenseService;

    public ChatService(AIAdviceService aiAdviceService,
                       ExpenseService expenseService) {

        this.aiAdviceService = aiAdviceService;
        this.expenseService = expenseService;
    }

    public String getReply(String userMessage, String email) {

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Please type something.";
        }

        String message = userMessage.toLowerCase();

        try {

            if(message.contains("expense") || message.contains("spending")){

                double total = expenseService.getMonthlyTotal(email);

                return "Your total expenses this month are ₹" + total;
            }

            return aiAdviceService.generateAdvice(email, userMessage);

        } catch (Exception e) {

            e.printStackTrace();
            return "Sorry, I couldn't fetch AI insights.";
        }
    }
}