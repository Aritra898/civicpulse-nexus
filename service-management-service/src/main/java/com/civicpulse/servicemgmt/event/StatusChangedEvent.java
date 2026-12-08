package com.civicpulse.servicemgmt.event;

import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record StatusChangedEvent(
        String applicationNumber,
        Long citizenId,
        String serviceType,
        ApplicationStatus from,
        ApplicationStatus to,
        String actor,
        String comment,
        LocalDateTime at) {

    public static StatusChangedEvent of(ServiceApplication app, ApplicationStatus from,
                                        String actor, String comment) {
        return new StatusChangedEvent(
                app.getApplicationNumber(),
                app.getCitizenId(),
                app.getServiceType().name(),
                from,
                app.getStatus(),
                actor,
                comment,
                LocalDateTime.now());
    }
}