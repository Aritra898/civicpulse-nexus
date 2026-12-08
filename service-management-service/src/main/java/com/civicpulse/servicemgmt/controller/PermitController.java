package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.PermitResponse;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import com.civicpulse.servicemgmt.service.PermitService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/permits")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OFFICER','COMMISSIONER','ADMIN')")
public class PermitController {

    private final PermitService permitService;

    @GetMapping
    public List<PermitResponse> list(@RequestParam(defaultValue = "ACTIVE") PermitStatus status) {
        return permitService.byStatus(status).stream().map(PermitResponse::from).toList();
    }

    @PostMapping("/{number}/renew")
    public PermitResponse renew(@PathVariable String number) {
        return PermitResponse.from(permitService.renew(number));
    }
}