package com.fingenius.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fingenius.backend.entity.Goal;
import com.fingenius.backend.repository.GoalRepository;

@Service
public class GoalService {

    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public List<Goal> getAllGoals() {
        return goalRepository.findAll();
    }

    public Goal createGoal(Goal goal) {
        goal.setSaved(0);
        return goalRepository.save(goal);
    }

    public void deleteGoal(Long id) {
        goalRepository.deleteById(id);
    }

    // ✅ ONLY THIS METHOD CONTROLS MONEY
    public Goal addMoney(Long id, double amount) {

        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));

        double remaining = goal.getTarget() - goal.getSaved();
        double actualAdd = Math.min(amount, remaining);

        goal.setSaved(goal.getSaved() + actualAdd);

        return goalRepository.save(goal);
    }

    // ❌ REMOVED updateSaved (VERY IMPORTANT)
}