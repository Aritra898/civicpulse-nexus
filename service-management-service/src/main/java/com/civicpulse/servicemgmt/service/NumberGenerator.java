package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.repository.ServiceApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
@RequiredArgsConstructor
public class NumberGenerator {

    private final ServiceApplicationRepository applicationRepo;

    /** APP-2026-1000 : prefix - year - running number from the database sequence */
    public String nextApplicationNumber() {
        long seq = applicationRepo.nextApplicationSequence();
        return "APP-%d-%04d".formatted(Year.now().getValue(), seq);
    }

    /** BC-2026-1000 : same year and number as the application, type prefix in front */
    public String documentNumberFor(ServiceApplication app) {
        String yearAndSeq = app.getApplicationNumber().substring("APP-".length());
        return app.getServiceType().getPrefix() + "-" + yearAndSeq;
    }
}