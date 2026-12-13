package com.civicpulse.welfare.event;

import com.civicpulse.welfare.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class DisbursementEventPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    // Send ONLY after the database transaction has committed
    public void publishAfterCommit(DisbursementPaidEvent e) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                String payload = json.writeValueAsString(e);
                kafka.send(KafkaConfig.TOPIC_PAID, e.department(), payload)
                     .whenComplete((r, ex) -> {
                         if (ex != null) log.error("Kafka send failed for {}", e.reference(), ex);
                         else log.info("Event sent {} partition {}", e.reference(),
                                 r.getRecordMetadata().partition());
                     });
            }
        });
    }
}