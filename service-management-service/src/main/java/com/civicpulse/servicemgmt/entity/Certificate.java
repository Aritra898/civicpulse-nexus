package com.civicpulse.servicemgmt.entity;

import com.civicpulse.servicemgmt.enums.ServiceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "certificate")
@Getter @Setter @NoArgsConstructor
public class Certificate {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_number", nullable = false, unique = true)
    private String certificateNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", unique = true)
    private ServiceApplication application;

    @Column(name = "issued_to", nullable = false) private String issuedTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false)
    private ServiceType serviceType;

    @Column(name = "pdf_path", nullable = false) private String pdfPath;
    @Column(name = "sha256_hash", nullable = false) private String sha256Hash;
    @Column(nullable = false, columnDefinition = "text") private String signature;
    @Column(name = "signed_by", nullable = false) private String signedBy;

    @CreationTimestamp
    @Column(name = "issued_at", updatable = false)
    private LocalDateTime issuedAt;

    @Column(name = "download_count", nullable = false) private int downloadCount;
    @Column(nullable = false) private boolean revoked;
}