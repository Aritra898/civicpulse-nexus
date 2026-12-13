package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.BeneficiaryStatus;
import com.civicpulse.welfare.domain.DisbursementStatus;
import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.domain.WelfareScheme;
import com.civicpulse.welfare.dto.SchemeRequest;
import com.civicpulse.welfare.dto.SchemeResponse;
import com.civicpulse.welfare.dto.SchemeSummary;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import com.civicpulse.welfare.repository.BeneficiaryRepository;
import com.civicpulse.welfare.repository.DisbursementRepository;
import com.civicpulse.welfare.repository.SchemeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchemeService {

    private final SchemeRepository schemes;
    private final BeneficiaryRepository beneficiaries;
    private final DisbursementRepository disbursements;
    private final AuditService audit;

    @Transactional
    public SchemeResponse create(SchemeRequest r, String actor) {
        if (schemes.existsByCode(r.code())) throw new BusinessRuleException("Scheme code already exists");
        if (r.endDate().isBefore(r.startDate())) throw new BusinessRuleException("End date before start date");
        if (r.minAge() > r.maxAge()) throw new BusinessRuleException("minAge greater than maxAge");

        var s = new WelfareScheme();
        s.setCode(r.code());
        s.setName(r.name());
        s.setDepartment(r.department());
        s.setDescription(r.description());
        s.setAllocatedBudget(r.allocatedBudget());
        s.setBenefitAmount(r.benefitAmount());
        s.setMinAge(r.minAge());
        s.setMaxAge(r.maxAge());
        s.setMaxAnnualIncome(r.maxAnnualIncome());
        s.setStartDate(r.startDate());
        s.setEndDate(r.endDate());
        schemes.save(s);
        audit.log(actor, "SCHEME_CREATED", "scheme", s.getId(), s.getCode());
        return SchemeResponse.from(s);
    }

    @Transactional(readOnly = true)
    public List<SchemeResponse> list() {
        return schemes.findAll().stream().map(SchemeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public WelfareScheme get(Long id) {
        return schemes.findById(id)
                .orElseThrow(() -> new NotFoundException("Scheme " + id + " not found"));
    }

    @Transactional
    public SchemeResponse changeStatus(Long id, SchemeStatus target, String actor) {
        var s = get(id);
        s.setStatus(target);
        audit.log(actor, "SCHEME_" + target, "scheme", id, s.getCode());
        return SchemeResponse.from(s);
    }

    @Transactional(readOnly = true)
    public SchemeSummary summary(Long id) {
        var s = get(id);
        BigDecimal paid = disbursements.sumBySchemeAndStatus(id, DisbursementStatus.PAID);
        long count = beneficiaries.countBySchemeIdAndStatus(id, BeneficiaryStatus.ACTIVE);
        BigDecimal pct = s.getAllocatedBudget().signum() == 0 ? BigDecimal.ZERO
                : paid.multiply(BigDecimal.valueOf(100))
                      .divide(s.getAllocatedBudget(), 1, RoundingMode.HALF_UP);
        return new SchemeSummary(id, s.getCode(), s.getName(), s.getDepartment(), count,
                s.getAllocatedBudget(), paid, pct);
    }
}