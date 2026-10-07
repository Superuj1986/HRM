package com.hrm.dto;

import com.hrm.model.TaskMaster;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignmentDetailDTO {
    private String id;
    private String employeeId;
    private String departmentId;
    private String period;
    private Double targetValue;
    private String status;
    private Double weight;
    private Double actualValue;
    private TaskMaster taskMaster;
}