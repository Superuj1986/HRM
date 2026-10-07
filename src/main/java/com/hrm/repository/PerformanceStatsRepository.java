package com.hrm.repository;

import com.hrm.model.PerformanceStats;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PerformanceStatsRepository extends MongoRepository<PerformanceStats, String> {
    List<PerformanceStats> findByScopeTypeAndReviewPeriod(String scopeType, String reviewPeriod);

    @Query("{ 'scopeType': ?0, 'reviewPeriod': ?1 }")
    List<PerformanceStats> findByScopeTypeAndReviewPeriodOrderByAverageScoreDesc(
            String scopeType, String reviewPeriod, Pageable pageable);
    List<PerformanceStats> findByDepartmentIdAndReviewPeriod(String departmentId, String reviewPeriod);
    List<PerformanceStats> findByDepartmentIdAndReviewPeriodOrderByAverageScoreDesc(
            String departmentId, String reviewPeriod, Pageable pageable);
}