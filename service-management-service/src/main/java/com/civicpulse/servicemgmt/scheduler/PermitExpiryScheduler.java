package com.civicpulse.servicemgmt.scheduler;

import com.civicpulse.servicemgmt.entity.Permit;
import com.civicpulse.servicemgmt.enums.PermitStatus;
import com.civicpulse.servicemgmt.repository.PermitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class PermitExpiryScheduler {
    private final PermitRepository permitRepo;

    @Scheduled(cron = "0 0 1 * * *")  // every night at 01:00
    @Transactional
    public void updatePermitStatuses() {
        LocalDate today = LocalDate.now();
        List<Permit> soon = permitRepo.findByValidUntilBetweenAndStatus(
            today, today.plusDays(30), PermitStatus.ACTIVE);
        soon.forEach(p -> p.setStatus(PermitStatus.EXPIRING_SOON));
        List<Permit> expired = permitRepo.findByValidUntilBeforeAndStatusIn(
            today, EnumSet.of(PermitStatus.ACTIVE, PermitStatus.EXPIRING_SOON));
        expired.forEach(p -> p.setStatus(PermitStatus.EXPIRED));
        log.info("Permit check: {} expiring soon, {} expired", soon.size(), expired.size());
    }
}