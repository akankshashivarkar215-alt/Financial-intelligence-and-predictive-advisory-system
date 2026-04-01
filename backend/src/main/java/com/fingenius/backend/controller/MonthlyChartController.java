package com.fingenius.backend.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.service.MonthlyChartService;

@RestController
@RequestMapping("/api/chart")
@CrossOrigin(origins = "*")
public class MonthlyChartController {

    private final MonthlyChartService monthlyChartService;

    public MonthlyChartController(MonthlyChartService monthlyChartService) {
        this.monthlyChartService = monthlyChartService;
    }

    @GetMapping("/monthly")
    public Map<String, Double> getMonthlyChart(Authentication authentication) {

        String email = authentication.getName();

        return monthlyChartService.getMonthlyChart(email);
    }
}