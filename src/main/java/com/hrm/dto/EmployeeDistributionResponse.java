package com.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDistributionResponse {
    private String id;
    private String name;
    private Long count;
    private Double percentage;
    private Double averageScore;
}
