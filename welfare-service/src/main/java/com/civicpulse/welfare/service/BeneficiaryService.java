package com.civicpulse.welfare.service;

import com.civicpulse.welfare.client.CitizenClient;
import com.civicpulse.welfare.domain.Beneficiary;
import com.civicpulse.welfare.domain.BeneficiaryStatus;
import com.civicpulse.welfare.dto.EligibilityResult;
import com.civicpulse.welfare.dto.EnrollRequest;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import com.civicpulse.welfare.repository.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaries;
    private final SchemeService schemes;
    private final EligibilityService eligibility;
    private final CitizenClient citizens;
    private final AuditService audit;

    // Dry run: shows the validation screen result and saves NOTHING
    public EligibilityResult checkOnly(Long schemeId, EnrollRequest r) {
        var scheme = schemes.get(schemeId);
        var citizen = citizens.getCitizen(r.citizenId());
        return eligibility.check(scheme, citizen, r.declaredIncome(), LocalDate.now());
    }

    @Transactional
    public Beneficiary enroll(Long schemeId, EnrollRequest r, String actor) {
        var scheme = schemes.get(schemeId);
        if (beneficiaries.existsBySchemeIdAndCitizenId(schemeId, r.citizenId()))
            throw new BusinessRuleException("Citizen already enrolled in this scheme");

        var citizen = citizens.getCitizen(r.citizenId());
        var result = eligibility.check(scheme, citizen, r.declaredIncome(), LocalDate.now());

        var b = new Beneficiary();
        b.setSchemeId(schemeId);
        b.setCitizenId(citizen.id());
        b.setCitizenName(citizen.fullName());
        b.setDeclaredIncome(r.declaredIncome());
        b.setStatus(result.eligible() ? BeneficiaryStatus.ELIGIBLE : BeneficiaryStatus.REJECTED);
        b.setRejectionReason(result.eligible() ? null : String.join("; ", result.reasons()));
        beneficiaries.save(b);

        audit.log(actor, "BENEFICIARY_ENROLLED", "beneficiary", b.getId(), b.getStatus().name());
        return b;
    }

    @Transactional
    public Beneficiary changeStatus(Long id, BeneficiaryStatus target, String actor) {
        var b = beneficiaries.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiary " + id));
        boolean ok = (target == BeneficiaryStatus.ACTIVE
                        && (b.getStatus() == BeneficiaryStatus.ELIGIBLE
                            || b.getStatus() == BeneficiaryStatus.SUSPENDED))
                  || (target == BeneficiaryStatus.SUSPENDED && b.getStatus() == BeneficiaryStatus.ACTIVE);
        if (!ok) throw new BusinessRuleException("Cannot move " + b.getStatus() + " to " + target);
        b.setStatus(target);
        audit.log(actor, "BENEFICIARY_" + target, "beneficiary", id, b.getCitizenName());
        return b;
    }

    @Transactional(readOnly = true)
    public Page<Beneficiary> search(Long schemeId, BeneficiaryStatus status, Pageable p) {
        return status == null ? beneficiaries.findBySchemeId(schemeId, p)
                              : beneficiaries.findBySchemeIdAndStatus(schemeId, status, p);
    }
}