package com.hrm.repository;

import com.hrm.model.PerformanceReview;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PerformanceReviewRepository extends MongoRepository<PerformanceReview, String> {
    List<PerformanceReview> findByEmployeeIdAndReviewPeriod(String employeeId, String reviewPeriod);
    List<PerformanceReview> findByDepartmentIdAndReviewPeriod(String departmentId, String reviewPeriod);
    List<PerformanceReview> findByEmployee_IdInAndReviewPeriod(List<String> employeeIds, String reviewPeriod);
    void deleteByIdIn(List<String> ids);
}
