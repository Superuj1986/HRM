package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "contracts")
public class Contract {
    @Id
    private String id;
    private String name;
    private String contractType;
    private BigDecimal salary;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String notes;

    @DBRef
    private Employee employee;
}