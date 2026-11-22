package com.civicpulse.grievance.dto;

import com.civicpulse.grievance.entity.GrievanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull(message = "Target status is required")
        GrievanceStatus status,

        @Size(max = 500)
        String remarks,

        @Size(max = 1000)
        String resolutionNotes,

        String performedBy
) {}