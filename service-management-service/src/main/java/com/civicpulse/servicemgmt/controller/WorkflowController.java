package com.civicpulse.servicemgmt.controller;

import com.civicpulse.servicemgmt.dto.ApplicationResponse;
import com.civicpulse.servicemgmt.dto.DecisionRequest;
import com.civicpulse.servicemgmt.dto.DocumentResponse;
import com.civicpulse.servicemgmt.dto.VerifyDocumentRequest;
import com.civicpulse.servicemgmt.service.ApprovalWorkflowService;
import com.civicpulse.servicemgmt.service.DocumentVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class WorkflowController {

    private final DocumentVerificationService documentService;
    private final ApprovalWorkflowService workflowService;

    @PostMapping(value = "/applications/{number}/documents",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('CITIZEN','ADMIN')")
    public DocumentResponse upload(@PathVariable String number,
                                   @RequestParam String documentType,
                                   @RequestPart("file") MultipartFile file) throws IOException {
        return documentService.upload(number, documentType, file);
    }

    @PutMapping("/documents/{id}/verify")
    @PreAuthorize("hasAnyRole('OFFICER','COMMISSIONER','ADMIN')")
    public DocumentResponse verify(@PathVariable Long id,
                                   @Valid @RequestBody VerifyDocumentRequest request) {
        return documentService.verify(id, request);
    }

    @PostMapping("/applications/{number}/decision")
    @PreAuthorize("hasAnyRole('OFFICER','COMMISSIONER','ADMIN')")
    public ApplicationResponse decide(@PathVariable String number,
                                      @Valid @RequestBody DecisionRequest request) {
        return workflowService.decide(number, request);
    }
}