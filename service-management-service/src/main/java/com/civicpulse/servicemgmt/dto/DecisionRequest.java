package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.enums.Decision;
import jakarta.validation.constraints.NotNull;

public record DecisionRequest(@NotNull Decision decision, String comment) { }