package com.hrm.dto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopEmployeeScore {
    private String employeeId;
    private String employeeName;
    private Double totalScore;
}