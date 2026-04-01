package com.fingenius.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fingenius.backend.entity.Goal;

public interface GoalRepository extends JpaRepository<Goal, Long> {
}