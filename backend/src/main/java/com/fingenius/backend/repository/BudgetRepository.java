package com.fingenius.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fingenius.backend.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByEmail(String email); // ✅ FIXED
}