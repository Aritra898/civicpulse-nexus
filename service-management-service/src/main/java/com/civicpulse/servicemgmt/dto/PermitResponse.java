package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.entity.Permit;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PermitResponse(String permitNumber, String businessName, String tradeCategory,
                             BigDecimal feeAmount, LocalDate validFrom, LocalDate validUntil,
                             PermitStatus status) {
    public static PermitResponse from(Permit p) {
        return new PermitResponse(p.getPermitNumber(), p.getBusinessName(), p.getTradeCategory(),
            p.getFeeAmount(), p.getValidFrom(), p.getValidUntil(), p.getStatus());
    }
}