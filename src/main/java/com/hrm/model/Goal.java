package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal {
    private String name;
    private String description;
    private Double target;
    private Double achieved;
    private Double completionPercentage;
    private Date deadline;
    private GoalStatus status = GoalStatus.NOT_STARTED;
    private List<String> kpiOkrTags;
    private Double weight = 1.0;

    public enum GoalStatus {
        NOT_STARTED, IN_PROGRESS, COMPLETED, FAILED
    }

    public void calculateCompletion() {
        if (target != null && target > 0 && achieved != null) {
            this.completionPercentage = (achieved / target) * 100.0;
        } else {
            this.completionPercentage = 0.0;
        }
    }
}