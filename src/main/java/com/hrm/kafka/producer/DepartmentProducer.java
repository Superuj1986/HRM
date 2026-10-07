package com.hrm.kafka.producer;

import com.hrm.events.DepartmentDeletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class DepartmentProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DepartmentProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendDepartmentDeleted(String departmentId) {
        DepartmentDeletedEvent event = new DepartmentDeletedEvent(departmentId);
        kafkaTemplate.send("department-events", departmentId, event);
    }
}