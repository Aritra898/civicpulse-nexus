package com.civicpulse.welfare.web;

import com.civicpulse.welfare.domain.Beneficiary;
import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.dto.*;
import com.civicpulse.welfare.service.BeneficiaryService;
import com.civicpulse.welfare.service.SchemeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/welfare/schemes")
@RequiredArgsConstructor
public class SchemeController {

    private final SchemeService schemes;
    private final BeneficiaryService beneficiaries;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public SchemeResponse create(@Valid @RequestBody SchemeRequest r, Authentication auth) {
        return schemes.create(r, auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<SchemeResponse> list() { return schemes.list(); }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public SchemeResponse activate(@PathVariable Long id, Authentication auth) {
        return schemes.changeStatus(id, SchemeStatus.ACTIVE, auth.getName());
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public SchemeResponse close(@PathVariable Long id, Authentication auth) {
        return schemes.changeStatus(id, SchemeStatus.CLOSED, auth.getName());
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public SchemeSummary summary(@PathVariable Long id) { return schemes.summary(id); }

    @PostMapping("/{id}/eligibility")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    public EligibilityResult eligibility(@PathVariable Long id, @Valid @RequestBody EnrollRequest r) {
        return beneficiaries.checkOnly(id, r);
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    @ResponseStatus(HttpStatus.CREATED)
    public Beneficiary enroll(@PathVariable Long id, @Valid @RequestBody EnrollRequest r,
                              Authentication auth) {
        return beneficiaries.enroll(id, r, auth.getName());
    }
}