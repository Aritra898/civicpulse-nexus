package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.repository.DisbursementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplianceService {

    private final DisbursementRepository disbursements;

    // Returns the list of broken rules; empty list = compliant
    public List<String> validate(Beneficiary b, WelfareScheme s, String period) {
        List<String> v = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 1 beneficiary must be ACTIVE
        if (b.getStatus() != BeneficiaryStatus.ACTIVE)
            v.add("Beneficiary is " + b.getStatus() + ", not ACTIVE");
        // 2 scheme must be ACTIVE
        if (s.getStatus() != SchemeStatus.ACTIVE)
            v.add("Scheme is " + s.getStatus());
        // 3 today must be within scheme dates
        if (today.isBefore(s.getStartDate()) || today.isAfter(s.getEndDate()))
            v.add("Scheme is outside its dates");
        // 4 period cannot be in the future
        if (YearMonth.parse(period).isAfter(YearMonth.now()))
            v.add("Payment period " + period + " is in the future");
        // 5 no duplicate payment for the same month (failed payments may be retried)
        if (disbursements.existsByBeneficiaryIdAndPaymentPeriodAndStatusNot(
                b.getId(), period, DisbursementStatus.FAILED))
            v.add("Beneficiary already has a payment for " + period);
        // 6 scheme must still have money: allocated - (paid + pending) >= one benefit
        BigDecimal used = disbursements.sumBySchemeAndStatus(s.getId(), DisbursementStatus.PAID)
                .add(disbursements.sumBySchemeAndStatus(s.getId(), DisbursementStatus.PENDING));
        if (s.getAllocatedBudget().subtract(used).compareTo(s.getBenefitAmount()) < 0)
            v.add("Scheme allocation exhausted");
        return v;
    }
}