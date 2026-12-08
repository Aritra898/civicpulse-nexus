package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.VerificationResponse;
import com.civicpulse.servicemgmt.service.CertificateService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
public class CertificateController {
    private final CertificateService certificateService;

    @GetMapping("/{number}/download")
    public ResponseEntity<byte[]> download(@PathVariable String number,
                                           HttpServletRequest http) throws IOException {
        byte[] pdf = certificateService.download(number, http.getRemoteAddr());
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + number + ".pdf\"")
            .body(pdf);
    }

    @GetMapping("/{number}/verify")
    public VerificationResponse verify(@PathVariable String number) {
        return certificateService.verify(number);
    }
}