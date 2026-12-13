package com.civicpulse.welfare.repository;

import com.civicpulse.welfare.domain.WelfareScheme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchemeRepository extends JpaRepository<WelfareScheme, Long> {
    boolean existsByCode(String code);
}