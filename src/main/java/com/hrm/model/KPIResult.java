package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "kpi_result")
public class KPIResult {
    @Id
    private String id;

    private String assignmentId;

    private Double actualValue;

    private LocalDateTime recordedAt;
}
