package com.civicpulse.servicemgmt.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ApplicationStatus {
    SUBMITTED, UNDER_VERIFICATION, VERIFIED, APPROVED, ISSUED, REJECTED;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> NEXT =
            new EnumMap<>(ApplicationStatus.class);

    static {
        NEXT.put(SUBMITTED,          EnumSet.of(UNDER_VERIFICATION, REJECTED));
        NEXT.put(UNDER_VERIFICATION, EnumSet.of(VERIFIED, REJECTED));
        NEXT.put(VERIFIED,           EnumSet.of(APPROVED, REJECTED));
        NEXT.put(APPROVED,           EnumSet.of(ISSUED));
        NEXT.put(ISSUED,             EnumSet.noneOf(ApplicationStatus.class));
        NEXT.put(REJECTED,           EnumSet.noneOf(ApplicationStatus.class));
    }

    public boolean canMoveTo(ApplicationStatus target) {
        return NEXT.get(this).contains(target);
    }

    public boolean isFinal() {
        return NEXT.get(this).isEmpty();
    }
}