package com.hrm.dto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KPIRequest {
    private String employeeId;
    private String kpiMasterId;
    private Double weight;
    private String period;
}
