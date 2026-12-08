package com.civicpulse.servicemgmt.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic serviceEventsTopic() {
        return TopicBuilder.name("service-events")
                .partitions(6)
                .replicas(1)
                .build();
    }
}