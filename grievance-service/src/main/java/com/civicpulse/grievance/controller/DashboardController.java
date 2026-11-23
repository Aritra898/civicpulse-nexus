package com.civicpulse.grievance.controller;

import com.civicpulse.grievance.dto.DashboardSummary;
import com.civicpulse.grievance.service.GrievanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final GrievanceService service;

    public DashboardController(GrievanceService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return service.dashboard();
    }
}