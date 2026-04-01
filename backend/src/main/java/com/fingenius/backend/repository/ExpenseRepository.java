package com.fingenius.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fingenius.backend.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Fetch expenses case-insensitive
    List<Expense> findByUserEmailIgnoreCase(String userEmail);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE LOWER(e.userEmail) = LOWER(:email)")
    Double sumByUserEmailIgnoreCase(@Param("email") String email);
}