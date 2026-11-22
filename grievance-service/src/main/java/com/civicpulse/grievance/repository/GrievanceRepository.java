package com.civicpulse.grievance.repository;

import com.civicpulse.grievance.entity.Grievance;
import com.civicpulse.grievance.entity.GrievanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GrievanceRepository extends JpaRepository<Grievance, Long> {

    Optional<Grievance> findByGrievanceNumber(String grievanceNumber);

    List<Grievance> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);

    List<Grievance> findByStatusInAndSlaDueAtBefore(Collection<GrievanceStatus> statuses,
                                                     LocalDateTime time);

    long countByStatus(GrievanceStatus status);

    long countByStatusIn(Collection<GrievanceStatus> statuses);

    long countByCreatedAtAfter(LocalDateTime time);

    long countByStatusInAndSlaBreachedFalse(Collection<GrievanceStatus> statuses);

    long countByStatusInAndSlaBreachedTrue(Collection<GrievanceStatus> statuses);
}