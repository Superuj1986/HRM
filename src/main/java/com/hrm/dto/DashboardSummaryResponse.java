package com.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {
    private Long totalEmployees;
    private Long totalDepartments;
    private Long totalContracts;
    private Double turnoverRate;
    private Long activeEmployees;
    private Long inactiveEmployees;
}
