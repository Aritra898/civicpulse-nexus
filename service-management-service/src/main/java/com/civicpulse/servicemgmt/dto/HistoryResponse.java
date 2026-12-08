package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record HistoryResponse(ApplicationStatus from, ApplicationStatus to, String by,
                              String role, String comment, LocalDateTime at) { }
                              