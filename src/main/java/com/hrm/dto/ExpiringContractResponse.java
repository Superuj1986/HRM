package com.hrm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpiringContractResponse {
    private String contractId;
    private String employeeName;
    private String employeeId;
    private Date endDate;
    private Long daysUntilExpiry;
    private String contractType;
}
