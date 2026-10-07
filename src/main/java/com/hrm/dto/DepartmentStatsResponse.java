package com.hrm.dto;

import lombok.*;

@Data
@AllArgsConstructor
public class DepartmentStatsResponse {
    private String departmentId;
    private String departmentName;
    private Double averageScore;
    private Long reviewCount;
    private String reviewPeriod;
}
