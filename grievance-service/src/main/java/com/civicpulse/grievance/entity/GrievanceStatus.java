package com.civicpulse.grievance.entity;

import java.util.Set;

public enum GrievanceStatus {
    REGISTERED, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, REJECTED;

    public Set<GrievanceStatus> allowedNext() {
        return switch (this) {
            case REGISTERED -> Set.of(ASSIGNED, REJECTED);
            case ASSIGNED    -> Set.of(IN_PROGRESS, REJECTED);
            case IN_PROGRESS -> Set.of(RESOLVED);
            case RESOLVED    -> Set.of(CLOSED, IN_PROGRESS);
            case CLOSED, REJECTED -> Set.of();
        };
    }

    public boolean canMoveTo(GrievanceStatus target) {
        return allowedNext().contains(target);
    }

    public boolean isOpen() {
        return this == REGISTERED || this == ASSIGNED || this == IN_PROGRESS;
    }
}