package com.civicpulse.welfare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.domain.WelfareScheme;
import com.civicpulse.welfare.dto.CitizenDto;
import com.civicpulse.welfare.dto.EligibilityResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class EligibilityServiceTest {

    private final EligibilityService service = new EligibilityService();
    private final LocalDate today = LocalDate.of(2026, 12, 14);

    // PMAY-like scheme: age 18-70, income limit 15000, open all fiscal year
    private WelfareScheme scheme(SchemeStatus status, LocalDate end) {
        WelfareScheme s = mock(WelfareScheme.class);
        when(s.getStatus()).thenReturn(status);
        when(s.getStartDate()).thenReturn(LocalDate.of(2026, 4, 1));
        when(s.getEndDate()).thenReturn(end);
        when(s.getMinAge()).thenReturn(18);
        when(s.getMaxAge()).thenReturn(70);
        when(s.getMaxAnnualIncome()).thenReturn(new BigDecimal("15000"));
        return s;
    }

    private CitizenDto citizen(LocalDate dob) {
        return new CitizenDto(1L, "Ramesh Kumar", dob, 12);
    }

    @Test
    void eligibleCitizenPasses() {
        EligibilityResult r = service.check(
                scheme(SchemeStatus.ACTIVE, LocalDate.of(2027, 3, 31)),
                citizen(LocalDate.of(1985, 5, 10)),
                new BigDecimal("12000"), today);

        assertTrue(r.eligible());
        assertTrue(r.reasons().isEmpty());
    }

    @Test
    void tooYoungAndTooRichGivesTwoReasons() {
        EligibilityResult r = service.check(
                scheme(SchemeStatus.ACTIVE, LocalDate.of(2027, 3, 31)),
                citizen(LocalDate.of(2015, 1, 1)),
                new BigDecimal("50000"), today);

        assertFalse(r.eligible());
        assertEquals(2, r.reasons().size());
    }

    @Test
    void inactiveSchemeFails() {
        SchemeStatus notActive = Arrays.stream(SchemeStatus.values())
                .filter(s -> s != SchemeStatus.ACTIVE)
                .findFirst().orElseThrow();

        EligibilityResult r = service.check(
                scheme(notActive, LocalDate.of(2027, 3, 31)),
                citizen(LocalDate.of(1985, 5, 10)),
                new BigDecimal("12000"), today);

        assertFalse(r.eligible());
        assertTrue(r.reasons().contains("Scheme is not active"));
    }

    @Test
    void expiredSchemeFails() {
        EligibilityResult r = service.check(
                scheme(SchemeStatus.ACTIVE, LocalDate.of(2026, 6, 30)),
                citizen(LocalDate.of(1985, 5, 10)),
                new BigDecimal("12000"), today);

        assertFalse(r.eligible());
        assertTrue(r.reasons().contains("Scheme is outside its start/end dates"));
    }
}