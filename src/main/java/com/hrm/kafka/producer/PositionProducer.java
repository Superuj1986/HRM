package com.hrm.kafka.producer;

import com.hrm.events.PositionDeletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PositionProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PositionProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPositionDeleted(String positionId) {
        PositionDeletedEvent event = new PositionDeletedEvent(positionId);
        kafkaTemplate.send("position-events", positionId, event);
    }
}