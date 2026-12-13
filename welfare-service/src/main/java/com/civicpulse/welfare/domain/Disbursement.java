package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "disbursement")
@Getter @Setter @NoArgsConstructor
public class Disbursement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "beneficiary_id", nullable = false) private Long beneficiaryId;
    @Column(name = "scheme_id", nullable = false)      private Long schemeId;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(name = "payment_period", nullable = false) private String paymentPeriod;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private DisbursementStatus status = DisbursementStatus.PENDING;

    private String reference;
    @Column(name = "created_by", nullable = false) private String createdBy;
    @Column(name = "approved_by") private String approvedBy;
    @Column(name = "created_at") private Instant createdAt = Instant.now();
    @Column(name = "paid_at") private Instant paidAt;
}