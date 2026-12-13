package com.civicpulse.budget.event;

import com.civicpulse.budget.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class DisbursementPaidConsumer {
    private final BudgetService budgetService;
    private final JsonMapper json;

    @KafkaListener(topics = "welfare.disbursement.paid", groupId = "budget-service")
    public void onPaid(String payload) {
        var e = json.readValue(payload, DisbursementPaidEvent.class);
        log.info("Received payment event {} for {}", e.reference(), e.department());
        budgetService.recordDisbursement(e.department(), e.fiscalYear(), e.amount(), e.reference(),
                "Welfare payout " + e.schemeCode() + " citizen " + e.citizenId());
    }
}