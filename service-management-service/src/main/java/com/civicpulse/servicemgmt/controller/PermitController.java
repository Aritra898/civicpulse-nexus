package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.PermitResponse;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/permits")
@RequiredArgsConstructor
public class PermitController {
    private final PermitService permitService;
    private final CurrentUser currentUser;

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

    private void requireStaff() {
        if (!currentUser.isStaff()) throw new ForbiddenException("Staff only");
    }
}