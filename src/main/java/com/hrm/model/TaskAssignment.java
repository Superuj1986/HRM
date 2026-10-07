package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "task_assignment")
public class TaskAssignment {
    @Id
    private String id;

    private String kpiId;
    private String employeeId;
    private String departmentId;

    private String period;
    private Double targetValue;
    private Double weight;

    private String status;
    private LocalDateTime assignedAt;

    private Double actualValue;

    private LocalDateTime recordedAt;
}
