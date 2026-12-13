package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.Beneficiary;
import com.civicpulse.welfare.domain.Disbursement;
import com.civicpulse.welfare.domain.DisbursementStatus;
import com.civicpulse.welfare.dto.ComplianceResult;
import com.civicpulse.welfare.dto.DisbursementRequest;
import com.civicpulse.welfare.event.DisbursementEventPublisher;
import com.civicpulse.welfare.event.DisbursementPaidEvent;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import com.civicpulse.welfare.repository.BeneficiaryRepository;
import com.civicpulse.welfare.repository.DisbursementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DisbursementService {

    private final DisbursementRepository disbursements;
    private final BeneficiaryRepository beneficiaries;
    private final SchemeService schemes;
    private final ComplianceService compliance;
    private final DisbursementEventPublisher publisher;
    private final AuditService audit;

    // Dry run for the "Compliance check" validation screen
    @Transactional(readOnly = true)
    public ComplianceResult check(DisbursementRequest r) {
        var b = findBeneficiary(r.beneficiaryId());
        var v = compliance.validate(b, schemes.get(b.getSchemeId()), r.paymentPeriod());
        return new ComplianceResult(v.isEmpty(), v);
    }

    // STEP 1 (officer): create a PENDING payment
    @Transactional
    public Disbursement create(DisbursementRequest r, String officer) {
        var b = findBeneficiary(r.beneficiaryId());
        var scheme = schemes.get(b.getSchemeId());
        var violations = compliance.validate(b, scheme, r.paymentPeriod());
        if (!violations.isEmpty())
            throw new BusinessRuleException("Compliance failed: " + String.join("; ", violations));

        var d = new Disbursement();
        d.setBeneficiaryId(b.getId());
        d.setSchemeId(scheme.getId());
        d.setAmount(scheme.getBenefitAmount());   // amount comes from the scheme, NOT from the client
        d.setPaymentPeriod(r.paymentPeriod());
        d.setCreatedBy(officer);
        disbursements.save(d);
        audit.log(officer, "DISBURSEMENT_CREATED", "disbursement", d.getId(), d.getAmount().toPlainString());
        return d;
    }

    // STEP 2 (commissioner): approve -> PAID -> Kafka event
    @Transactional
    public Disbursement approve(Long id, String commissioner) {
        var d = disbursements.findById(id)
                .orElseThrow(() -> new NotFoundException("Disbursement " + id));
        if (d.getStatus() != DisbursementStatus.PENDING)
            throw new BusinessRuleException("Only PENDING payments can be approved");
        if (d.getCreatedBy().equals(commissioner))
            throw new BusinessRuleException("Creator cannot approve own payment");

        d.setStatus(DisbursementStatus.PAID);
        d.setApprovedBy(commissioner);
        d.setPaidAt(Instant.now());
        d.setReference("DISB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        var scheme = schemes.get(d.getSchemeId());
        var b = findBeneficiary(d.getBeneficiaryId());
        publisher.publishAfterCommit(new DisbursementPaidEvent(d.getId(), d.getReference(),
                scheme.getId(), scheme.getCode(), scheme.getDepartment(), fiscalYear(LocalDate.now()),
                b.getId(), b.getCitizenId(), d.getAmount(), d.getPaidAt()));
        audit.log(commissioner, "DISBURSEMENT_APPROVED", "disbursement", id, d.getReference());
        return d;
    }

    @Transactional(readOnly = true)
    public List<Disbursement> list(Long schemeId) {
        return disbursements.findBySchemeIdOrderByCreatedAtDesc(schemeId);
    }

    private Beneficiary findBeneficiary(Long id) {
        return beneficiaries.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiary " + id));
    }

    // Indian fiscal year runs April to March: Nov 2026 -> "2026-27", Feb 2027 -> "2026-27"
    static String fiscalYear(LocalDate d) {
        int start = d.getMonthValue() >= 4 ? d.getYear() : d.getYear() - 1;
        return start + "-" + String.valueOf(start + 1).substring(2);
    }
}