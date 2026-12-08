package com.civicpulse.servicemgmt.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Table(name = "download_log")
@Immutable
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DownloadLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_id", nullable = false) private Long certificateId;
    @Column(name = "downloaded_by", nullable = false) private String downloadedBy;
    @Column(name = "ip_address") private String ipAddress;

    @CreationTimestamp
    @Column(name = "downloaded_at", updatable = false)
    private LocalDateTime downloadedAt;

    public DownloadLog(Long certificateId, String downloadedBy, String ipAddress) {
        this.certificateId = certificateId;
        this.downloadedBy = downloadedBy;
        this.ipAddress = ipAddress;
    }
}