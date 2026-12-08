package com.civicpulse.servicemgmt.entity;

import com.civicpulse.servicemgmt.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "service_application")
@Getter @Setter @NoArgsConstructor
public class ServiceApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_number", nullable = false, unique = true, length = 20)
    private String applicationNumber;

    @Column(name = "citizen_id", nullable = false)
    private Long citizenId;

    @Column(name = "applicant_name", nullable = false, length = 120)
    private String applicantName;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false, length = 30)
    private ServiceType serviceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "form_data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> formData = new HashMap<>();

    @Column(name = "department_code", length = 20)
    private String departmentCode;

    @Column(name = "sla_due_at")
    private LocalDateTime slaDueAt;

    @Column(length = 500)
    private String remarks;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApplicationDocument> documents = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public void addDocument(ApplicationDocument doc) {
        documents.add(doc);
        doc.setApplication(this);
    }
}