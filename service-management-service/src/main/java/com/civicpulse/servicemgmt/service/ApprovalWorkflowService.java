package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.dto.ApplicationResponse;
import com.civicpulse.servicemgmt.dto.DecisionRequest;
import com.civicpulse.servicemgmt.entity.ApprovalHistory;
import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.enums.Decision;
import com.civicpulse.servicemgmt.exception.BadRequestException;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.exception.InvalidStateException;
import com.civicpulse.servicemgmt.exception.NotFoundException;
import com.civicpulse.servicemgmt.repository.ApprovalHistoryRepository;
import com.civicpulse.servicemgmt.repository.ServiceApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.civicpulse.servicemgmt.event.StatusChangedEvent;
import org.springframework.context.ApplicationEventPublisher;

@Service
@RequiredArgsConstructor
public class ApprovalWorkflowService {

    private final ApprovalHistoryRepository historyRepo;
    private final ServiceApplicationRepository applicationRepo;
    private final CurrentUser currentUser;
    private final CertificateService certificateService;
    private final PermitService permitService;
    private final ApplicationEventPublisher eventPublisher;

    /** The ONE place where status changes happen. Must run inside a caller's transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void transition(ServiceApplication app, ApplicationStatus target, String comment) {
        ApplicationStatus current = app.getStatus();
        if (!current.canMoveTo(target)) {
            throw new InvalidStateException(
                    "Cannot move " + app.getApplicationNumber() + " from " + current + " to " + target);
        }
        app.setStatus(target);
        historyRepo.save(new ApprovalHistory(app.getId(), current, target,
                currentUser.username(), currentUser.mainRole(), comment));
         eventPublisher.publishEvent(StatusChangedEvent.of(app, current, currentUser.username(), comment));
    }

    /** Officer / commissioner decision on a VERIFIED application. */
    @Transactional
    public ApplicationResponse decide(String applicationNumber, DecisionRequest req) {
        if (!currentUser.isStaff()) {
            throw new ForbiddenException("Only officers can decide on applications");
        }
        ServiceApplication app = applicationRepo.findByApplicationNumber(applicationNumber)
                .orElseThrow(() -> new NotFoundException("Application " + applicationNumber));

        if (req.decision() == Decision.REJECT) {
            if (req.comment() == null || req.comment().isBlank()) {
                throw new BadRequestException("A reason is mandatory when rejecting");
            }
            app.setRemarks(req.comment());
            transition(app, ApplicationStatus.REJECTED, req.comment());
            return ApplicationResponse.from(app);
        }

        // APPROVE is a critical action - commissioner (or admin) only
        if (!currentUser.hasRole("COMMISSIONER") && !currentUser.hasRole("ADMIN")) {
            throw new ForbiddenException("Only a Commissioner can approve applications");
        }

        transition(app, ApplicationStatus.APPROVED,
                req.comment() == null ? "Approved" : req.comment());

        if (app.getServiceType().isPermit()) {
    permitService.createPermit(app);
        }
                

        // NEXT STEP: certificate / permit issuing and the move to ISSUED are added here.
        certificateService.issue(app);
transition(app, ApplicationStatus.ISSUED, "Certificate generated and digitally signed");
return ApplicationResponse.from(app);   
    }
}