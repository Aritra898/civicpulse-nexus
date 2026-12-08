package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.dto.ApplicationResponse;
import com.civicpulse.servicemgmt.dto.HistoryResponse;
import com.civicpulse.servicemgmt.dto.SubmitApplicationRequest;
import com.civicpulse.servicemgmt.entity.ApprovalHistory;
import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.event.StatusChangedEvent;
import com.civicpulse.servicemgmt.exception.BadRequestException;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.exception.InvalidStateException;
import com.civicpulse.servicemgmt.exception.NotFoundException;
import com.civicpulse.servicemgmt.repository.ApprovalHistoryRepository;
import com.civicpulse.servicemgmt.repository.ServiceApplicationRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    static final Set<ApplicationStatus> OPEN = EnumSet.of(
            ApplicationStatus.SUBMITTED, ApplicationStatus.UNDER_VERIFICATION,
            ApplicationStatus.VERIFIED, ApplicationStatus.APPROVED);

    private final ServiceApplicationRepository applicationRepo;
    private final ApprovalHistoryRepository historyRepo;
    private final NumberGenerator numberGenerator;
    private final CurrentUser currentUser;
     private final ApplicationEventPublisher events;

    @Transactional
    public ApplicationResponse submit(SubmitApplicationRequest req) {
        // 1. A citizen can apply only for himself / herself
        if (currentUser.hasRole("CITIZEN") && !currentUser.isStaff()
                && !req.citizenId().equals(currentUser.citizenId())) {
            throw new ForbiddenException("You can apply only for your own citizen id");
        }

        // 2. Every required field for this certificate type must be present
        List<String> missing = req.serviceType().getRequiredFields().stream()
                .filter(field -> isBlank(req.formData().get(field)))
                .toList();
        if (!missing.isEmpty()) {
            throw new BadRequestException("Missing fields for " + req.serviceType() + ": " + missing);
        }

        // 3. No duplicate open application for the same service
        if (applicationRepo.existsByCitizenIdAndServiceTypeAndStatusIn(
                req.citizenId(), req.serviceType(), OPEN)) {
            throw new InvalidStateException("An open " + req.serviceType()
                    + " application already exists for this citizen");
        }

        // 4. Build and save
        ServiceApplication app = new ServiceApplication();
        app.setApplicationNumber(numberGenerator.nextApplicationNumber());
        app.setCitizenId(req.citizenId());
        app.setApplicantName(req.applicantName().trim());
        app.setServiceType(req.serviceType());
        app.setFormData(req.formData());
        app.setDepartmentCode(req.serviceType().getDepartmentCode());
        app.setSlaDueAt(LocalDateTime.now().plusDays(req.serviceType().getSlaDays()));
        app = applicationRepo.save(app);

        // 5. First audit entry (from = null)
        historyRepo.save(new ApprovalHistory(app.getId(), null, ApplicationStatus.SUBMITTED,
                currentUser.username(), currentUser.mainRole(), "Application submitted"));
         events.publishEvent(StatusChangedEvent.of(app, null, currentUser.username(), "Application submitted"));

        return ApplicationResponse.from(app);
    }

    /** Load an application; citizens may only see their own. */
    @Transactional(readOnly = true)
    public ServiceApplication findAccessible(String applicationNumber) {
        ServiceApplication app = applicationRepo.findByApplicationNumber(applicationNumber)
                .orElseThrow(() -> new NotFoundException("Application " + applicationNumber));
        if (!currentUser.isStaff() && !app.getCitizenId().equals(currentUser.citizenId())) {
            throw new ForbiddenException("Not your application");
        }
        return app;
    }

    @Transactional(readOnly = true)
    public ApplicationResponse get(String applicationNumber) {
        return ApplicationResponse.from(findAccessible(applicationNumber));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> myApplications() {
        Long citizenId = currentUser.citizenId();
        if (citizenId == null) {
            throw new BadRequestException("X-Citizen-Id header is required");
        }
        return applicationRepo.findByCitizenIdOrderBySubmittedAtDesc(citizenId)
                .stream().map(ApplicationResponse::from).toList();
    }

    /** Work queue: oldest SLA first, so officers handle urgent cases first. */
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> queue(Set<ApplicationStatus> statuses, Pageable page) {
        if (!currentUser.isStaff()) {
            throw new ForbiddenException("Only officers can view the work queue");
        }
        return applicationRepo.findByStatusInOrderBySlaDueAtAsc(statuses, page)
                .map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(String applicationNumber) {
        ServiceApplication app = findAccessible(applicationNumber);
        return historyRepo.findByApplicationIdOrderByActionAtAsc(app.getId()).stream()
                .map(h -> new HistoryResponse(h.getFromStatus(), h.getToStatus(),
                        h.getActionBy(), h.getActionRole(), h.getComment(), h.getActionAt()))
                .toList();
    }

    private static boolean isBlank(Object value) {
        return value == null || value.toString().isBlank();
    }
}