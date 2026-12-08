package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.entity.*;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import com.civicpulse.servicemgmt.exception.*;
import com.civicpulse.servicemgmt.repository.PermitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PermitService {
    private static final Map<String, BigDecimal> FEES = Map.of(
        "RETAIL", new BigDecimal("2500.00"),
        "FOOD", new BigDecimal("4000.00"),
        "MANUFACTURING", new BigDecimal("10000.00"));
    private static final BigDecimal DEFAULT_FEE = new BigDecimal("3000.00");

    private final PermitRepository permitRepo;
    private final NumberGenerator numberGenerator;

    public Permit createPermit(ServiceApplication app) {
        Map<String, Object> f = app.getFormData();
        String category = f.get("tradeCategory").toString().toUpperCase();
        Permit p = new Permit();
        p.setPermitNumber(numberGenerator.documentNumberFor(app));
        p.setApplication(app);
        p.setBusinessName(f.get("businessName").toString());
        p.setTradeCategory(category);
        p.setBusinessAddress(f.get("businessAddress").toString());
        p.setFeeAmount(FEES.getOrDefault(category, DEFAULT_FEE));
        p.setValidFrom(LocalDate.now());
        p.setValidUntil(LocalDate.now().plusYears(1).minusDays(1));
        p.setStatus(PermitStatus.ACTIVE);
        return permitRepo.save(p);
    }

    @Transactional
    public Permit renew(String permitNumber) {
        Permit p = permitRepo.findByPermitNumber(permitNumber)
            .orElseThrow(() -> new NotFoundException("Permit " + permitNumber));
        if (p.getStatus() != PermitStatus.EXPIRING_SOON && p.getStatus() != PermitStatus.EXPIRED) {
            throw new InvalidStateException("Only expiring or expired permits can be renewed");
        }
        LocalDate start = p.getValidUntil().isBefore(LocalDate.now())
            ? LocalDate.now() : p.getValidUntil().plusDays(1);
        p.setValidFrom(start);
        p.setValidUntil(start.plusYears(1).minusDays(1));
        p.setStatus(PermitStatus.ACTIVE);
        return p;
    }

    @Transactional(readOnly = true)
    public List<Permit> byStatus(PermitStatus status) {
        return permitRepo.findByStatus(status);
    }
}