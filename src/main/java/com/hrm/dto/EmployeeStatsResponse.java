package com.hrm.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeStatsResponse {
    private String employeeId;
    private String employeeName;
    private String departmentId;
    private String departmentName;
    private Double averageScore;
    private Long reviewCount;
    private String reviewPeriod;
}
