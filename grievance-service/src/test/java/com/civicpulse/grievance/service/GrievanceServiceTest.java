package com.civicpulse.grievance.service;

import com.civicpulse.grievance.client.CitizenClient;
import com.civicpulse.grievance.dto.StatusUpdateRequest;
import com.civicpulse.grievance.entity.*;
import com.civicpulse.grievance.exception.BusinessRuleException;
import com.civicpulse.grievance.repository.GrievanceHistoryRepository;
import com.civicpulse.grievance.repository.GrievanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class GrievanceServiceTest {

    GrievanceRepository repo = mock(GrievanceRepository.class);
    GrievanceHistoryRepository historyRepo = mock(GrievanceHistoryRepository.class);
    CitizenClient citizenClient = mock(CitizenClient.class);
    GrievanceService service;
    Grievance g;

    @BeforeEach
    void setUp() {
        service = new GrievanceService(repo, historyRepo, citizenClient, 24, 3);
        g = new Grievance();
        g.setId(1L);
        g.setGrievanceNumber("GRV-2026-000001");
        g.setCategory(GrievanceCategory.WATER_SUPPLY);
        g.setSeverity(Severity.HIGH);
        g.setDepartment(Department.WATER);
        g.setStatus(GrievanceStatus.IN_PROGRESS);
        g.setSlaHours(48);
        g.setSlaDueAt(LocalDateTime.now().plusHours(10));
        when(repo.findById(1L)).thenReturn(Optional.of(g));
    }

    @Test
    void resolveWithoutNotes_isRejected() {
        var req = new StatusUpdateRequest(GrievanceStatus.RESOLVED, null, "short", "officer");
        assertThatThrownBy(() -> service.updateStatus(1L, req))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Resolution notes");
    }

    @Test
    void resolveWithNotes_withinSla_isMet() {
        var req = new StatusUpdateRequest(GrievanceStatus.RESOLVED, "fixed",
                "Pipeline leak repaired and supply restored", "officer");
        var res = service.updateStatus(1L, req);
        assertThat(res.status()).isEqualTo("RESOLVED");
        assertThat(res.slaStatus()).isEqualTo("MET");
    }

    @Test
    void invalidTransition_isRejected() {
        var req = new StatusUpdateRequest(GrievanceStatus.CLOSED, null, null, "officer");
        assertThatThrownBy(() -> service.updateStatus(1L, req))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Invalid transition");
    }

    @Test
    void escalate_increasesLevel_andFlagsBreach() {
        var res = service.escalate(1L, "No water for 3 days");
        assertThat(res.escalationLevel()).isEqualTo(1);
        assertThat(g.isSlaBreached()).isTrue();
    }
}