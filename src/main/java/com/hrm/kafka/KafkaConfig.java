package com.hrm.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
    @Bean
    public NewTopic employeeEventsTopic() {
        return new NewTopic("employee-events",3,(short) 1);
    }
    @Bean
    public NewTopic departmentEventsTopic() {
        return new NewTopic("department-events", 3, (short) 1);
    }
    @Bean
    public NewTopic positionEventsTopic() {
        return new NewTopic("position-events", 3, (short) 1);
    }
    @Bean
    public NewTopic performanceCalculation() {
        return new NewTopic("performance-calculation", 3, (short) 1);
    }
    @Bean
    public NewTopic contractEventsTopic() { return new NewTopic("contract-events", 3, (short) 1); }
}