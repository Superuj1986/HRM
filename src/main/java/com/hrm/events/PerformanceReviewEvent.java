package com.hrm.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceReviewEvent {
    private String reviewId;
    private String employeeId;
    private String departmentId;
    private Double overallScore;
    private String reviewPeriod;
}