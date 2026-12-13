package com.civicpulse.welfare.service;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final JdbcClient jdbc;

    public AuditService(JdbcClient jdbc) { this.jdbc = jdbc; }

    // Only INSERT, never UPDATE or DELETE, so the audit trail cannot be changed
    public void log(String actor, String action, String entity, Object entityId, String details) {
        jdbc.sql("INSERT INTO audit_log(actor, action, entity, entity_id, details) VALUES (?,?,?,?,?)")
            .params(actor, action, entity, String.valueOf(entityId), details)
            .update();
    }
}