package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "beneficiary")
@Getter @Setter @NoArgsConstructor
public class Beneficiary {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scheme_id", nullable = false) private Long schemeId;
    @Column(name = "citizen_id", nullable = false) private Long citizenId;
    @Column(name = "citizen_name", nullable = false) private String citizenName;
    @Column(name = "declared_income", nullable = false) private BigDecimal declaredIncome;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private BeneficiaryStatus status;

    @Column(name = "rejection_reason") private String rejectionReason;
    @Column(name = "enrolled_at") private Instant enrolledAt = Instant.now();
}