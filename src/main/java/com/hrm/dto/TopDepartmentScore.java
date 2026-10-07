package com.hrm.dto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopDepartmentScore {
    private String departmentId;
    private String departmentName;
    private Double totalScore;
}
