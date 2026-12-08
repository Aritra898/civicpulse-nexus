package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.enums.ServiceType;

import java.time.LocalDateTime;
import java.util.List;

public record ApplicationResponse(
        String applicationNumber, String applicantName, ServiceType serviceType,
        ApplicationStatus status, String departmentCode, LocalDateTime submittedAt,
        LocalDateTime slaDueAt, boolean slaBreached, String remarks,
        List<DocumentResponse> documents) {

    public static ApplicationResponse from(ServiceApplication a) {
        boolean breached = !a.getStatus().isFinal()
                && a.getSlaDueAt() != null
                && LocalDateTime.now().isAfter(a.getSlaDueAt());
        return new ApplicationResponse(a.getApplicationNumber(), a.getApplicantName(),
                a.getServiceType(), a.getStatus(), a.getDepartmentCode(), a.getSubmittedAt(),
                a.getSlaDueAt(), breached, a.getRemarks(),
                a.getDocuments().stream().map(DocumentResponse::from).toList());
    }
}