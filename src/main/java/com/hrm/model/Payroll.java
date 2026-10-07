package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "payrolls")
public class Payroll {
    @Id
    private String id;

    @DBRef
    private Employee employee;

    private BigDecimal baseSalary;
    private List<Allowance> allowances;

    @DBRef
    private List<Requital> bonus;

    @DBRef
    private List<Requital> deductions;

    private BigDecimal grossSalary;
    private BigDecimal netSalary;

    private Date paidAt;

    private String period;
    private Date createdAt;
    private Date updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Allowance {
        private String id;
        private String name;
        private BigDecimal amount;
    }
}