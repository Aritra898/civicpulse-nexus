package com.civicpulse.servicemgmt.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventRelay {

    static final String TOPIC = "service-events";

    private final KafkaTemplate<String, ServiceEvent> kafka;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatusChanged(StatusChangedEvent e) {
        ServiceEvent event = new ServiceEvent(
                "APPLICATION_" + e.to().name(),
                e.applicationNumber(),
                e.citizenId(),
                e.serviceType(),
                e.from() == null ? null : e.from().name(),
                e.to().name(),
                e.actor(),
                e.comment(),
                e.at());

        kafka.send(TOPIC, e.applicationNumber(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Kafka publish failed for {}", e.applicationNumber(), ex);
                    } else {
                        log.info("Kafka event {} sent for {}", event.eventType(), e.applicationNumber());
                    }
                });
    }
}