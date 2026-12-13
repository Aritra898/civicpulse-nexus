package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "welfare_scheme")
@Getter @Setter @NoArgsConstructor
public class WelfareScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false) private String name;
    @Column(nullable = false) private String department;
    private String description;

    @Column(name = "allocated_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal allocatedBudget;

    @Column(name = "benefit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal benefitAmount;

    @Column(name = "min_age")           private int minAge;
    @Column(name = "max_age")           private int maxAge;
    @Column(name = "max_annual_income") private BigDecimal maxAnnualIncome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchemeStatus status = SchemeStatus.DRAFT;

    @Column(name = "start_date") private LocalDate startDate;
    @Column(name = "end_date")   private LocalDate endDate;
}