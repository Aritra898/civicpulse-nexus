package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.config.AppProperties;
import com.civicpulse.servicemgmt.dto.DocumentResponse;
import com.civicpulse.servicemgmt.dto.VerifyDocumentRequest;
import com.civicpulse.servicemgmt.entity.ApplicationDocument;
import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.enums.DocumentStatus;
import com.civicpulse.servicemgmt.exception.BadRequestException;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.exception.InvalidStateException;
import com.civicpulse.servicemgmt.exception.NotFoundException;
import com.civicpulse.servicemgmt.repository.ApplicationDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentVerificationService {

    private static final Set<String> ALLOWED_TYPES =
            Set.of("application/pdf", "image/jpeg", "image/png");

    private final ApplicationService applicationService;
    private final ApplicationDocumentRepository documentRepo;
    private final ApprovalWorkflowService workflow;
    private final CurrentUser currentUser;
    private final AppProperties props;

    @Transactional
    public DocumentResponse upload(String applicationNumber, String documentType,
                                   MultipartFile file) throws IOException {
        ServiceApplication app = applicationService.findAccessible(applicationNumber);

        // 1. Upload allowed only while documents are still being collected / checked
        if (app.getStatus() != ApplicationStatus.SUBMITTED
                && app.getStatus() != ApplicationStatus.UNDER_VERIFICATION) {
            throw new InvalidStateException("Documents cannot be added in status " + app.getStatus());
        }

        // 2. Basic file checks
        if (file.isEmpty()) throw new BadRequestException("File is empty");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Only PDF, JPG and PNG files are accepted");
        }
        byte[] bytes = file.getBytes();
        if (!contentMatchesType(bytes, contentType)) {
            throw new BadRequestException("File content does not match its declared type");
        }

        // 3. Fingerprint + store under a random name (never trust the user's file name)
        String sha256 = DigitalSignatureService.sha256Hex(bytes);
        Path folder = props.storageRoot().resolve("uploads").resolve(applicationNumber);
        Files.createDirectories(folder);
        Path target = folder.resolve(UUID.randomUUID() + extensionFor(contentType));
        Files.write(target, bytes);

        // 4. Save metadata row
        ApplicationDocument doc = new ApplicationDocument();
        doc.setDocumentType(documentType.toUpperCase());
        doc.setOriginalName(Objects.requireNonNullElse(file.getOriginalFilename(), "file"));
        doc.setStoredPath(target.toString());
        doc.setContentType(contentType);
        doc.setSizeBytes(bytes.length);
        doc.setSha256(sha256);
        app.addDocument(doc);
        return DocumentResponse.from(documentRepo.save(doc));
    }

    @Transactional
    public DocumentResponse verify(Long documentId, VerifyDocumentRequest req) {
        if (!currentUser.isStaff()) {
            throw new ForbiddenException("Only officers can verify documents");
        }
        ApplicationDocument doc = documentRepo.findById(documentId)
                .orElseThrow(() -> new NotFoundException("Document " + documentId));
        ServiceApplication app = doc.getApplication();

        if (req.status() == DocumentStatus.PENDING) {
            throw new BadRequestException("Choose VERIFIED or REJECTED");
        }
        if (req.status() == DocumentStatus.REJECTED
                && (req.reason() == null || req.reason().isBlank())) {
            throw new BadRequestException("A reason is required when rejecting a document");
        }

        // First officer action on this application starts the verification stage
        if (app.getStatus() == ApplicationStatus.SUBMITTED) {
            workflow.transition(app, ApplicationStatus.UNDER_VERIFICATION, "Verification started");
        }
        if (app.getStatus() != ApplicationStatus.UNDER_VERIFICATION) {
            throw new InvalidStateException("Application is " + app.getStatus());
        }

        doc.setStatus(req.status());
        doc.setVerifiedBy(currentUser.username());
        doc.setVerifiedAt(LocalDateTime.now());
        doc.setRejectionReason(req.reason());

        // When every document is VERIFIED the whole application becomes VERIFIED
        boolean allVerified = app.getDocuments().stream()
                .allMatch(d -> d.getStatus() == DocumentStatus.VERIFIED);
        if (allVerified) {
            workflow.transition(app, ApplicationStatus.VERIFIED, "All documents verified");
        }
        return DocumentResponse.from(doc);
    }

    /** "Magic bytes": the first bytes of a file reveal its real format. */
    private static boolean contentMatchesType(byte[] b, String type) {
        if (b.length < 4) return false;
        return switch (type) {
            case "application/pdf" -> b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F';
            case "image/png"       -> (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N';
            case "image/jpeg"      -> (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8;
            default -> false;
        };
    }

    private static String extensionFor(String type) {
        return switch (type) {
            case "application/pdf" -> ".pdf";
            case "image/png" -> ".png";
            default -> ".jpg";
        };
    }
}