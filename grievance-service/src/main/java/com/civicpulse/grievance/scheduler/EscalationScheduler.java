package com.civicpulse.grievance.scheduler;

import com.civicpulse.grievance.service.GrievanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(EscalationScheduler.class);
    private final GrievanceService service;

    public EscalationScheduler(GrievanceService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${civic.escalation.check-interval-ms:60000}", initialDelay = 10000)
    public void checkSla() {
        int escalated = service.escalateOverdue();
        if (escalated > 0) {
            log.warn("SLA monitor: escalated {} grievance(s)", escalated);
        } else {
            log.debug("SLA monitor: nothing overdue");
        }
    }
}