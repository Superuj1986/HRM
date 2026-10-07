package com.hrm.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "performanceReviews")
public class PerformanceReview {
    @Id
    private String id;
    @DBRef
    private Employee employee;

    private String departmentId;
    private String reviewPeriod;
    private Date startDate;
    private Date endDate;

    private ReviewStatus status = ReviewStatus.NOT_STARTED;
    private Double overallScore;
    private List<Goal> goals;

    public enum ReviewStatus {
        NOT_STARTED, IN_PROGRESS, COMPLETED, CLOSED
    }

    public void calculateOverallScore() {
        if (goals == null || goals.isEmpty()) {
            this.overallScore = 0.0;
            return;
        }
        double totalWeight = goals.stream()
                .mapToDouble(g -> g.getWeight() != null ? g.getWeight() : 1.0)
                .sum();

        double weightedScore = goals.stream()
                .mapToDouble(g -> {
                    g.calculateCompletion();
                    double weight = g.getWeight() != null ? g.getWeight() : 1.0;
                    return g.getCompletionPercentage() * weight;
                })
                .sum();

        this.overallScore = weightedScore / totalWeight;
    }
}