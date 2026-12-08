package com.civicpulse.servicemgmt.dto;

import java.time.LocalDateTime;

public record VerificationResponse(String certificateNumber, boolean valid, boolean revoked,
                                   String issuedTo, LocalDateTime issuedAt, String message) { }