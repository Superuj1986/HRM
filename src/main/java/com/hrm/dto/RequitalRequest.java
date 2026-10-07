package com.hrm.dto;

import com.hrm.model.Requital;
import lombok.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequitalRequest {
    private String employeeId;
    private String reason;
    private Double amount;
    private Date date;
    private String period;
    private Requital.Type type;
}