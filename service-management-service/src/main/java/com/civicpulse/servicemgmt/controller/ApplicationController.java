package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.ApplicationResponse;
import com.civicpulse.servicemgmt.dto.HistoryResponse;
import com.civicpulse.servicemgmt.dto.SubmitApplicationRequest;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('CITIZEN','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse submit(@Valid @RequestBody SubmitApplicationRequest request) {
        return service.submit(request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CITIZEN')")
    public List<ApplicationResponse> my() {
        return service.myApplications();
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('OFFICER','COMMISSIONER','ADMIN')")
    public Page<ApplicationResponse> queue(
            @RequestParam(defaultValue = "SUBMITTED,UNDER_VERIFICATION,VERIFIED") Set<ApplicationStatus> status,
            @PageableDefault(size = 20) Pageable page) {
        return service.queue(status, page);
    }

    @GetMapping("/{number}")
    public ApplicationResponse get(@PathVariable String number) {
        return service.get(number);
    }

    @GetMapping("/{number}/history")
    public List<HistoryResponse> history(@PathVariable String number) {
        return service.history(number);
    }
}