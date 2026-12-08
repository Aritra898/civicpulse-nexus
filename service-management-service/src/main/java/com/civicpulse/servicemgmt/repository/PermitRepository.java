package com.civicpulse.servicemgmt.repository;

import com.civicpulse.servicemgmt.entity.Permit;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PermitRepository extends JpaRepository<Permit, Long> {
    Optional<Permit> findByPermitNumber(String permitNumber);
    List<Permit> findByStatus(PermitStatus status);
    List<Permit> findByValidUntilBeforeAndStatusIn(LocalDate date, Collection<PermitStatus> s);
    List<Permit> findByValidUntilBetweenAndStatus(LocalDate from, LocalDate to, PermitStatus s);
}