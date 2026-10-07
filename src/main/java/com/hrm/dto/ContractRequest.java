package com.hrm.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractRequest {
    private String name;
    private String contractType;
    private BigDecimal salary;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String notes;
    private String employeeId;
}
