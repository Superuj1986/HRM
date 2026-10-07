package com.hrm.kafka.producer;

import com.hrm.events.TaskResultRecordedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CalculationProducer {
    private final KafkaTemplate<String, TaskResultRecordedEvent> kafkaTemplate;
    public CalculationProducer(KafkaTemplate<String, TaskResultRecordedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void sendKPICreated(TaskResultRecordedEvent event) {
        this.kafkaTemplate.send("performance-calculation", event.getAssignmentId(), event);
    }
}