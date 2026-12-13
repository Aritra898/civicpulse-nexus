package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.domain.WelfareScheme;
import com.civicpulse.welfare.dto.CitizenDto;
import com.civicpulse.welfare.dto.EligibilityResult;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
public class EligibilityService {

    // Pure function: no database access, so it is easy to unit test
    public EligibilityResult check(WelfareScheme scheme, CitizenDto citizen,
                                   BigDecimal declaredIncome, LocalDate today) {
        List<String> reasons = new ArrayList<>();

        // Rule 1: scheme must be open for applications
        if (scheme.getStatus() != SchemeStatus.ACTIVE)
            reasons.add("Scheme is not active");
        if (today.isBefore(scheme.getStartDate()) || today.isAfter(scheme.getEndDate()))
            reasons.add("Scheme is outside its start/end dates");

        // Rule 2: age from date of birth
        if (citizen.dateOfBirth() == null) {
            reasons.add("Citizen date of birth missing");
        } else {
            int age = Period.between(citizen.dateOfBirth(), today).getYears();
            if (age < scheme.getMinAge() || age > scheme.getMaxAge())
                reasons.add("Age " + age + " not in range " + scheme.getMinAge() + "-" + scheme.getMaxAge());
        }

        // Rule 3: income ceiling (compareTo, never == for BigDecimal)
        if (declaredIncome.compareTo(scheme.getMaxAnnualIncome()) > 0)
            reasons.add("Income " + declaredIncome + " is above limit " + scheme.getMaxAnnualIncome());

        return new EligibilityResult(reasons.isEmpty(), reasons);
    }
}