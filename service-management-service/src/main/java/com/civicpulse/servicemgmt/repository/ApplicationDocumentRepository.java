package com.civicpulse.servicemgmt.repository;

import com.civicpulse.servicemgmt.entity.ApplicationDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocument, Long> { }