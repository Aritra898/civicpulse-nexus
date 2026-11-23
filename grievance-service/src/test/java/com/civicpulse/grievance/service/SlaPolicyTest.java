package com.civicpulse.grievance.service;

import com.civicpulse.grievance.entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SlaPolicyTest {

    @Test
    void waterSupplyHigh_is48Hours() {
        assertThat(SlaPolicy.slaHours(GrievanceCategory.WATER_SUPPLY, Severity.HIGH)).isEqualTo(48);
    }

    @Test
    void criticalHalvesTheSla() {
        assertThat(SlaPolicy.slaHours(GrievanceCategory.WATER_SUPPLY, Severity.CRITICAL)).isEqualTo(24);
    }

    @Test
    void openGrievancePastDue_isBreached() {
        Grievance g = new Grievance();
        g.setStatus(GrievanceStatus.IN_PROGRESS);
        g.setSlaHours(48);
        g.setSlaDueAt(LocalDateTime.now().minusHours(1));
        assertThat(SlaPolicy.slaStatus(g, LocalDateTime.now())).isEqualTo(SlaPolicy.SlaStatus.BREACHED);
    }

    @Test
    void statusMachine_allowsOnlyValidMoves() {
        assertThat(GrievanceStatus.REGISTERED.canMoveTo(GrievanceStatus.ASSIGNED)).isTrue();
        assertThat(GrievanceStatus.REGISTERED.canMoveTo(GrievanceStatus.RESOLVED)).isFalse();
        assertThat(GrievanceStatus.CLOSED.allowedNext()).isEmpty();
    }
}