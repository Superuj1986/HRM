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
@Document(collection = "task_score")
public class TaskScore {
    @Id
    private String id;

    private String employeeId;
    private String departmentId;

    private String period;

    private Double rawScore;
    private Double finalScore;

    private LocalDateTime calculatedAt;
}