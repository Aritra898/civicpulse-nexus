package com.civicpulse.grievance.dto;

import com.civicpulse.grievance.entity.Grievance;
import com.civicpulse.grievance.service.SlaPolicy;

import java.time.LocalDateTime;

public record GrievanceResponse(
        Long id,
        String grievanceNumber,
        Long citizenId,
        String citizenCode,
        String citizenName,
        Integer wardNumber,
        String category,
        String severity,
        String title,
        String description,
        String location,
        String department,
        String departmentName,
        String assignedOfficer,
        String status,
        int escalationLevel,
        int slaHours,
        LocalDateTime slaDueAt,
        String slaStatus,
        long hoursRemaining,
        String resolutionNotes,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static GrievanceResponse from(Grievance g) {
        LocalDateTime now = LocalDateTime.now();
        return new GrievanceResponse(
                g.getId(), g.getGrievanceNumber(),
                g.getCitizenId(), g.getCitizenCode(), g.getCitizenName(), g.getWardNumber(),
                g.getCategory().name(), g.getSeverity().name(),
                g.getTitle(), g.getDescription(), g.getLocation(),
                g.getDepartment().name(), g.getDepartment().getDisplayName(),
                g.getAssignedOfficer(), g.getStatus().name(), g.getEscalationLevel(),
                g.getSlaHours(), g.getSlaDueAt(),
                SlaPolicy.slaStatus(g, now).name(),
                SlaPolicy.hoursRemaining(g, now),
                g.getResolutionNotes(), g.getResolvedAt(),
                g.getCreatedAt(), g.getUpdatedAt());
    }
}