package com.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KpiTrendResponse {
    private String period;
    private Double averageScore;
    private Long reviewCount;
    private String trend;
}
