package com.hrm.kafka.producer;

import com.hrm.events.PerformanceReviewEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PerformanceReviewProducer {
    private final KafkaTemplate<String, PerformanceReviewEvent> kafkaTemplate;

    public PerformanceReviewProducer(KafkaTemplate<String, PerformanceReviewEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendReviewCreated(PerformanceReviewEvent event) {
        kafkaTemplate.send("performance-review-created", event.getReviewId(), event);
    }

    public void sendReviewUpdated(PerformanceReviewEvent event) {
        kafkaTemplate.send("performance-review-updated", event.getReviewId(), event);
    }
}