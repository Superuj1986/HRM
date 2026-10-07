package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "allowances")
public class Allowance {
    @Id
    private String id;
    private String name;
    private BigDecimal amount;

    private Date effectiveFrom;
    private Date effectiveTo;

    private Date createdAt;
    private Date updatedAt;
}