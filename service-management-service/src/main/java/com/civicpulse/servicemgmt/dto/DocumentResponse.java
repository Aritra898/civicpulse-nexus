package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.entity.ApplicationDocument;
import com.civicpulse.servicemgmt.enums.DocumentStatus;

public record DocumentResponse(Long id, String documentType, String originalName,
                               DocumentStatus status, String rejectionReason) {

    public static DocumentResponse from(ApplicationDocument d) {
        return new DocumentResponse(d.getId(), d.getDocumentType(), d.getOriginalName(),
                d.getStatus(), d.getRejectionReason());
    }
}