package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "performanceStats")
public class PerformanceStats {
    @Id
    private String id;
    private String employeeId;
    private String employeeName;
    private String departmentId;
    private String departmentName;
    private Double averageScore;
    private Long reviewCount;
    private String reviewPeriod;
    private String scopeType;
    private String scopeKey;
}