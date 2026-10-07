package com.hrm.dto;
import com.hrm.model.Payroll;
import lombok.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollRequest {
    private String employeeId;
    private BigDecimal baseSalary;
    private List<String> allowanceIds;
    private List<String> bonusIds;
    private List<String> deductionIds;
    private String period;
    private Date paidAt;
}
