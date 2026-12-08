package com.civicpulse.servicemgmt.entity;

import com.civicpulse.servicemgmt.enums.PermitStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "permit")
@Getter @Setter @NoArgsConstructor
public class Permit {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "permit_number", nullable = false, unique = true)
    private String permitNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", unique = true)
    private ServiceApplication application;

    @Column(name = "business_name", nullable = false) private String businessName;
    @Column(name = "trade_category", nullable = false) private String tradeCategory;
    @Column(name = "business_address", nullable = false) private String businessAddress;

    @Column(name = "fee_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "valid_from", nullable = false) private LocalDate validFrom;
    @Column(name = "valid_until", nullable = false) private LocalDate validUntil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermitStatus status = PermitStatus.ACTIVE;
}