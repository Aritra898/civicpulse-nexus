package com.civicpulse.servicemgmt.event;

import java.time.LocalDateTime;

public record ServiceEvent(
        String eventType,
        String applicationNumber,
        Long citizenId,
        String serviceType,
        String fromStatus,
        String toStatus,
        String actor,
        String comment,
        LocalDateTime occurredAt) {
}