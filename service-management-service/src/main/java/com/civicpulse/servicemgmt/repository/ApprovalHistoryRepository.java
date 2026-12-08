package com.civicpulse.servicemgmt.repository;

import com.civicpulse.servicemgmt.entity.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {
    List<ApprovalHistory> findByApplicationIdOrderByActionAtAsc(Long applicationId);
}