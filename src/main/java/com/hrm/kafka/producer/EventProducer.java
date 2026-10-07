package com.hrm.kafka.producer;

import com.hrm.events.EmployeeEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventProducer {
    private final KafkaTemplate<String, EmployeeEvent> kafkaTemplate;
    public EventProducer(KafkaTemplate<String, EmployeeEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void sendEmployeeEvent(EmployeeEvent event) {
        this.kafkaTemplate.send("employee-events",event.getId(),event);
    }
}
