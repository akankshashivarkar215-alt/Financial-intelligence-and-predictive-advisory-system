package com.fingenius.backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fingenius.backend.service.ReportsService;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportsController {

    private final ReportsService reportsService;

    public ReportsController(ReportsService reportsService) {
        this.reportsService = reportsService;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary(Authentication auth) {

        String email = auth.getName(); // ✅ logged-in user

        Map<String, Object> response = new HashMap<>();

        response.put("currentMonthTotal",
                reportsService.getCurrentMonthTotal(email));

        response.put("prediction",
                reportsService.predictNextMonth(email));

        response.put("overspending",
                reportsService.detectOverspending(email));

        response.put("categorySummary",
                reportsService.getCategorySummary(email));
        
        response.put("recommendation",
        reportsService.getRecommendation(email));

        return response;
    }
}