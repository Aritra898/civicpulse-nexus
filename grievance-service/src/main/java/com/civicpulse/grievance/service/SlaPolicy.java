package com.civicpulse.grievance.service;

import com.civicpulse.grievance.entity.Grievance;
import com.civicpulse.grievance.entity.GrievanceCategory;
import com.civicpulse.grievance.entity.Severity;

import java.time.Duration;
import java.time.LocalDateTime;

public final class SlaPolicy {

    public enum SlaStatus { WITHIN_SLA, DUE_SOON, BREACHED, MET, MISSED }

    private SlaPolicy() { }

    public static int slaHours(GrievanceCategory category, Severity severity) {
        int hours = (int) Math.round(category.getBaseSlaHours() * severity.getSlaMultiplier());
        return Math.max(hours, 4);
    }

    public static LocalDateTime dueAt(LocalDateTime from, int slaHours) {
        return from.plusHours(slaHours);
    }

    public static SlaStatus slaStatus(Grievance g, LocalDateTime now) {
        if (!g.getStatus().isOpen()) {
            return g.isSlaBreached() ? SlaStatus.MISSED : SlaStatus.MET;
        }
        if (g.isSlaBreached() || now.isAfter(g.getSlaDueAt())) {
            return SlaStatus.BREACHED;
        }
        long minutesLeft = Duration.between(now, g.getSlaDueAt()).toMinutes();
        long warnMinutes = (long) (g.getSlaHours() * 60 * 0.2);
        return minutesLeft <= warnMinutes ? SlaStatus.DUE_SOON : SlaStatus.WITHIN_SLA;
    }

    public static long hoursRemaining(Grievance g, LocalDateTime now) {
        if (!g.getStatus().isOpen()) return 0;
        return Duration.between(now, g.getSlaDueAt()).toHours();
    }

    public static String levelName(int level) {
        return switch (level) {
            case 0 -> "Not escalated";
            case 1 -> "Level 1 - Department Head";
            case 2 -> "Level 2 - Municipal Commissioner";
            default -> "Level 3 - District Collector";
        };
    }
}