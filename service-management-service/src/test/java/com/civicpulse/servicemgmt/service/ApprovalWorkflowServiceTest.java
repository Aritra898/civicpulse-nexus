package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.dto.DecisionRequest;
import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.enums.Decision;
import com.civicpulse.servicemgmt.enums.ServiceType;
import com.civicpulse.servicemgmt.exception.BadRequestException;
import com.civicpulse.servicemgmt.exception.ForbiddenException;
import com.civicpulse.servicemgmt.exception.InvalidStateException;
import com.civicpulse.servicemgmt.repository.ApprovalHistoryRepository;
import com.civicpulse.servicemgmt.repository.ServiceApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApprovalWorkflowServiceTest {

    @Mock ApprovalHistoryRepository historyRepo;
    @Mock ServiceApplicationRepository applicationRepo;
    @Mock CertificateService certificateService;
    @Mock PermitService permitService;
    @Mock CurrentUser currentUser;  
    @Mock ApplicationEventPublisher events;
    @InjectMocks ApprovalWorkflowService workflow;      // real class, fake dependencies

    private ServiceApplication application(ApplicationStatus status) {
        ServiceApplication a = new ServiceApplication();
        a.setApplicationNumber("APP-2026-1000");
        a.setServiceType(ServiceType.BIRTH_CERTIFICATE);
        a.setStatus(status);
        when(applicationRepo.findByApplicationNumber("APP-2026-1000"))
                .thenReturn(Optional.of(a));
        return a;
    }

    @Test
    void commissionerApprovalIssuesCertificate() {
        ServiceApplication app = application(ApplicationStatus.VERIFIED);
        when(currentUser.isStaff()).thenReturn(true);
        when(currentUser.hasRole("COMMISSIONER")).thenReturn(true);

        var res = workflow.decide("APP-2026-1000",
                new DecisionRequest(Decision.APPROVE, "Documents in order"));

        assertNotNull(res);
        assertEquals(ApplicationStatus.ISSUED, app.getStatus());
        verify(certificateService).issue(app);                 // certificate generated
        verify(permitService, never()).createPermit(any());    // not a trade license
        verify(historyRepo, times(2)).save(any());             // APPROVED + ISSUED audited
    }

    @Test
    void officerCannotApprove() {
        application(ApplicationStatus.VERIFIED);
        when(currentUser.isStaff()).thenReturn(true);          // officer, but not commissioner

        assertThrows(ForbiddenException.class, () -> workflow.decide("APP-2026-1000",
                new DecisionRequest(Decision.APPROVE, null)));
        verify(certificateService, never()).issue(any());
    }

    @Test
    void cannotApproveUnverifiedApplication() {
        application(ApplicationStatus.SUBMITTED);
        when(currentUser.isStaff()).thenReturn(true);
        when(currentUser.hasRole("COMMISSIONER")).thenReturn(true);

        assertThrows(InvalidStateException.class, () -> workflow.decide("APP-2026-1000",
                new DecisionRequest(Decision.APPROVE, null)));
        verify(certificateService, never()).issue(any());
    }

    @Test
    void rejectionNeedsAReason() {
        application(ApplicationStatus.VERIFIED);
        when(currentUser.isStaff()).thenReturn(true);

        assertThrows(BadRequestException.class, () -> workflow.decide("APP-2026-1000",
                new DecisionRequest(Decision.REJECT, " ")));
    }

    @Test
    void citizenCannotDecide() {
        // isStaff() is false by default for the mock
        assertThrows(ForbiddenException.class, () -> workflow.decide("APP-2026-1000",
                new DecisionRequest(Decision.REJECT, "no")));
    }
}
