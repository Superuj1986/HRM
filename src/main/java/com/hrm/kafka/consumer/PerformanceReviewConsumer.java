package com.hrm.kafka.consumer;

import com.hrm.events.PerformanceReviewEvent;
import com.hrm.model.PerformanceReview;
import com.hrm.model.PerformanceStats;
import com.hrm.repository.DepartmentRepository;
import com.hrm.repository.EmployeeRepository;
import com.hrm.repository.PerformanceReviewRepository;
import com.hrm.repository.PerformanceStatsRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PerformanceReviewConsumer {
    private final PerformanceStatsRepository statsRepository;
    private final PerformanceReviewRepository reviewRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public PerformanceReviewConsumer(PerformanceStatsRepository statsRepository,
                                     PerformanceReviewRepository reviewRepository,
                                     EmployeeRepository employeeRepository,
                                     DepartmentRepository departmentRepository) {
        this.statsRepository = statsRepository;
        this.reviewRepository = reviewRepository;
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @KafkaListener(topics = "performance-review-created", groupId = "stats-service")
    public void handleReviewCreated(PerformanceReviewEvent event) {
        List<String> periods = buildPeriods(event.getReviewPeriod());

        for (String period : periods) {
            updateStatsIncremental("EMPLOYEE", event.getEmployeeId(), period, event.getOverallScore());
            if (event.getDepartmentId() != null) {
                updateStatsIncremental("DEPARTMENT", event.getDepartmentId(), period, event.getOverallScore());
            }
        }
    }

    @KafkaListener(topics = "performance-review-updated", groupId = "stats-service")
    public void handleReviewUpdated(PerformanceReviewEvent event) {
        List<String> periods = buildPeriods(event.getReviewPeriod());

        for (String period : periods) {
            recalcStats("EMPLOYEE", event.getEmployeeId(), period);
            if (event.getDepartmentId() != null) {
                recalcStats("DEPARTMENT", event.getDepartmentId(), period);
            }
        }
    }

    private List<String> buildPeriods(String reviewPeriod) {
        List<String> periods = new ArrayList<>();
        periods.add(reviewPeriod);
        if (reviewPeriod != null && reviewPeriod.matches("\\d{4}-\\d{2}")) {
            String year = reviewPeriod.substring(0, 4);
            periods.add(year);
        }
        periods.add("ALL");
        return periods;
    }

    private void updateStatsIncremental(String scopeType, String scopeId, String period, Double score) {
        String statsId = scopeType.toLowerCase() + "-" + scopeId + "-" + period;

        statsRepository.findById(statsId).ifPresentOrElse(stats -> {
            double newAvg = (stats.getAverageScore() * stats.getReviewCount() + score)
                    / (stats.getReviewCount() + 1);
            stats.setAverageScore(newAvg);
            stats.setReviewCount(stats.getReviewCount() + 1);

            enrichStatsWithNames(stats, scopeType, scopeId);

            statsRepository.save(stats);
        }, () -> {
            PerformanceStats newStats = new PerformanceStats();
            newStats.setId(statsId);
            newStats.setScopeType(scopeType.toUpperCase());
            newStats.setScopeKey(scopeId);
            newStats.setReviewPeriod(period);
            newStats.setAverageScore(score);
            newStats.setReviewCount(1L);

            enrichStatsWithNames(newStats, scopeType, scopeId);

            statsRepository.save(newStats);
        });
    }

    private void recalcStats(String scopeType, String scopeId, String period) {
        List<PerformanceReview> reviews;
        if ("EMPLOYEE".equalsIgnoreCase(scopeType)) {
            reviews = reviewRepository.findByEmployeeIdAndReviewPeriod(scopeId, period);
        } else {
            reviews = reviewRepository.findByDepartmentIdAndReviewPeriod(scopeId, period);
        }

        if (!reviews.isEmpty()) {
            double avg = reviews.stream()
                    .mapToDouble(r -> r.getOverallScore() != null ? r.getOverallScore() : 0.0)
                    .average()
                    .orElse(0.0);

            String statsId = scopeType.toLowerCase() + "-" + scopeId + "-" + period;
            PerformanceStats stats = statsRepository.findById(statsId).orElseGet(() -> {
                PerformanceStats newStats = new PerformanceStats();
                newStats.setId(statsId);
                newStats.setScopeType(scopeType.toUpperCase());
                newStats.setScopeKey(scopeId);
                newStats.setReviewPeriod(period);
                newStats.setAverageScore(0.0);
                newStats.setReviewCount(0L);

                enrichStatsWithNames(newStats, scopeType, scopeId);

                return newStats;
            });

            stats.setAverageScore(avg);
            stats.setReviewCount((long) reviews.size());
            enrichStatsWithNames(stats, scopeType, scopeId);

            statsRepository.save(stats);
        }
    }

    private void enrichStatsWithNames(PerformanceStats stats, String scopeType, String scopeId) {
        if ("EMPLOYEE".equalsIgnoreCase(scopeType)) {
            employeeRepository.findById(scopeId).ifPresent(emp -> {
                stats.setEmployeeId(emp.getId());
                stats.setEmployeeName(emp.getName());
                if (emp.getDepartmentId() != null && emp.getDepartmentName() != null) {
                    stats.setDepartmentId(emp.getDepartmentId());
                    stats.setDepartmentName(emp.getDepartmentName());
                } else {
                    throw new RuntimeException("Nhân viên " + emp.getId() + " không có phòng ban");
                }
            });
        } else if ("DEPARTMENT".equalsIgnoreCase(scopeType)) {
            departmentRepository.findById(scopeId).ifPresent(dep -> {
                stats.setDepartmentId(dep.getId());
                stats.setDepartmentName(dep.getName());
            });
        }
    }
}