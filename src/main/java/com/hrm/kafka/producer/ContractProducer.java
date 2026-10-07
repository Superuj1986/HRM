package com.hrm.kafka.producer;
import com.hrm.events.ContractEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ContractProducer {
    private final KafkaTemplate<String, ContractEvent> kafkaTemplate;
    public ContractProducer(KafkaTemplate<String, ContractEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void sendContractEvent(ContractEvent contractEvent) {
        this.kafkaTemplate.send("contract-events",contractEvent.getId(), contractEvent);
    }
}