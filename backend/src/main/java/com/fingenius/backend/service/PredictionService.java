package com.fingenius.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Expense;
import com.fingenius.backend.repository.ExpenseRepository;

@Service
public class PredictionService {

    private final ExpenseRepository expenseRepository;

    public PredictionService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public double predictNextMonth(String email){

        // FIX: case-insensitive email fetch
        List<Expense> expenses = expenseRepository.findByUserEmailIgnoreCase(email);

        if(expenses == null || expenses.isEmpty()){
            return 0;
        }

        double total = expenses.stream()
                .filter(e -> e.getDate() != null)
                .mapToDouble(Expense::getAmount)
                .sum();

        long months = expenses.stream()
                .filter(e -> e.getDate() != null)
                .map(e -> e.getDate().getMonth())
                .distinct()
                .count();

        if(months == 0){
            return 0;
        }

        return total / months;
    }
}