package com.hrm.dto;

import com.hrm.model.TaskMaster;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetailedKPIAssignmentDTO {
    private String assignmentId;
    private String employeeId;
    private TaskMaster kpi;
    private String status;
    private Double weight;
    private String period;
    private LocalDateTime assignedAt;
    private Double score;
}
