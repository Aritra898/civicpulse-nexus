package com.civicpulse.grievance.controller;

import com.civicpulse.grievance.dto.*;
import com.civicpulse.grievance.entity.Department;
import com.civicpulse.grievance.entity.GrievanceCategory;
import com.civicpulse.grievance.entity.GrievanceStatus;
import com.civicpulse.grievance.entity.Severity;
import com.civicpulse.grievance.service.GrievanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceController {

    private final GrievanceService service;

    public GrievanceController(GrievanceService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GrievanceResponse register(@Valid @RequestBody GrievanceRequest request) {
        return service.register(request);
    }

    @GetMapping
    public List<GrievanceResponse> list(@RequestParam(required = false) GrievanceStatus status,
                                        @RequestParam(required = false) Department department,
                                        @RequestParam(required = false) Integer ward,
                                        @RequestParam(required = false) Long citizenId) {
        return service.list(status, department, ward, citizenId);
    }

    @GetMapping("/{id}")
    public GrievanceResponse get(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/track/{number}")
    public GrievanceResponse track(@PathVariable String number) {
        return service.getByNumber(number);
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id) {
        return service.history(id);
    }

    @PostMapping("/{id}/assign")
    public GrievanceResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return service.assign(id, request);
    }
        @PatchMapping("/{id}/status")
    public GrievanceResponse updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(id, request);
    }

    @PostMapping("/{id}/escalate")
    public GrievanceResponse escalate(@PathVariable Long id,
                                      @RequestBody(required = false) Map<String, String> body) {
        return service.escalate(id, body == null ? null : body.get("reason"));
    }

    @PostMapping("/{id}/simulate-breach")
    public GrievanceResponse simulateBreach(@PathVariable Long id) {
        return service.simulateBreach(id);
    }

    @GetMapping("/meta")
    public Map<String, Object> meta() {
        return Map.of(
                "categories", GrievanceCategory.values(),
                "severities", Severity.values(),
                "departments", Department.values(),
                "statuses", GrievanceStatus.values());
    }
}



