package com.civicpulse.servicemgmt.repository;

import com.civicpulse.servicemgmt.entity.DownloadLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DownloadLogRepository extends JpaRepository<DownloadLog, Long> {
    long countByCertificateId(Long certificateId);
}