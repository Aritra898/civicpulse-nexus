package com.civicpulse.servicemgmt.repository;

import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;
import com.civicpulse.servicemgmt.enums.ServiceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ServiceApplicationRepository extends JpaRepository<ServiceApplication, Long> {

    Optional<ServiceApplication> findByApplicationNumber(String applicationNumber);

    List<ServiceApplication> findByCitizenIdOrderBySubmittedAtDesc(Long citizenId);

    Page<ServiceApplication> findByStatusInOrderBySlaDueAtAsc(
            Collection<ApplicationStatus> statuses, Pageable pageable);

    boolean existsByCitizenIdAndServiceTypeAndStatusIn(
            Long citizenId, ServiceType type, Collection<ApplicationStatus> statuses);

    List<ServiceApplication> findBySlaDueAtBeforeAndStatusIn(
            LocalDateTime now, Collection<ApplicationStatus> statuses);

    @Query(value = "SELECT nextval('application_seq')", nativeQuery = true)
    long nextApplicationSequence();
}