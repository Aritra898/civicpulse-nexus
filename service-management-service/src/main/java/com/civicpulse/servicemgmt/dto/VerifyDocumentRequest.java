package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.enums.DocumentStatus;
import jakarta.validation.constraints.NotNull;

public record VerifyDocumentRequest(@NotNull DocumentStatus status, String reason) { }