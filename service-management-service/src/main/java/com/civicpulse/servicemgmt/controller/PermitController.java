package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.PermitResponse;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.service.CurrentUser;
import com.civicpulse.servicemgmt.service.PermitService;
import lombok.RequiredArgsConstructor;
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
public class PermitController {

    private final PermitService permitService;
    private final CurrentUser currentUser;

    /** Permits are for officers, commissioners and admins only. */
    private void requireStaff() {
        if (!currentUser.isStaff()) {
            throw new ForbiddenException("Only officers can manage permits");
        }
    }

    @GetMapping
    public List<PermitResponse> list(@RequestParam(defaultValue = "ACTIVE") PermitStatus status) {
        requireStaff();
        return permitService.byStatus(status).stream().map(PermitResponse::from).toList();
    }

    @PostMapping("/{number}/renew")
    public PermitResponse renew(@PathVariable String number) {
        requireStaff();
        return PermitResponse.from(permitService.renew(number));
    }
}