package com.civicpulse.welfare.web;

import com.civicpulse.welfare.domain.Disbursement;
import com.civicpulse.welfare.dto.ComplianceResult;
import com.civicpulse.welfare.dto.DisbursementRequest;
import com.civicpulse.welfare.service.DisbursementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/welfare/disbursements")
@RequiredArgsConstructor
public class DisbursementController {

    private final DisbursementService service;

    @PostMapping("/compliance")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public ComplianceResult compliance(@Valid @RequestBody DisbursementRequest r) {
        return service.check(r);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    @ResponseStatus(HttpStatus.CREATED)
    public Disbursement create(@Valid @RequestBody DisbursementRequest r, Authentication a) {
        return service.create(r, a.getName());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('COMMISSIONER')")
    public Disbursement approve(@PathVariable Long id, Authentication a) {
        return service.approve(id, a.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<Disbursement> list(@RequestParam Long schemeId) {
        return service.list(schemeId);
    }
}