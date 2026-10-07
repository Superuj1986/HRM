package com.hrm.dto;

import com.hrm.model.Goal;
import com.hrm.model.PerformanceReview;
import lombok.*;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReviewRequest {
    private String employeeId;
    private String departmentId;
    private String reviewPeriod;
    private Date startDate;
    private Date endDate;
    private PerformanceReview.ReviewStatus status;
    private List<Goal> goals;
}