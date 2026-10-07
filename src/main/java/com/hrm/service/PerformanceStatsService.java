package com.hrm.service;

import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.PerformanceStats;
import com.hrm.repository.PerformanceStatsRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class PerformanceStatsService {
    private final PerformanceStatsRepository statsRepository;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(PerformanceStatsService.class);

    public PerformanceStatsService(PerformanceStatsRepository statsRepository,
                                   LuceneIndexService luceneIndexService) {
        this.statsRepository = statsRepository;
        this.luceneIndexService = luceneIndexService;
    }
    public PerformanceStats getEmployeeStats(String employeeId, String period) {
        String id = "employee-" + employeeId + "-" + period;
        return statsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thống kê cho nhân viên " + employeeId));
    }

    public PerformanceStats getDepartmentStats(String departmentId, String period) {
        String id = "department-" + departmentId + "-" + period;
        return statsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thống kê cho phòng ban " + departmentId));
    }

    public List<PerformanceStats> getAllEmployeesStats(String period) {
        return statsRepository.findByScopeTypeAndReviewPeriod("EMPLOYEE", period);
    }

    public List<PerformanceStats> getAllDepartmentsStats(String period) {
        return statsRepository.findByScopeTypeAndReviewPeriod("DEPARTMENT", period);
    }
    public List<PerformanceStats> getEmployeesInDepartmentStats(String departmentId, String period) {
        return statsRepository.findByDepartmentIdAndReviewPeriod(departmentId, period);
    }
    public List<PerformanceStats> getTopEmployeesInDepartment(String departmentId, String period, int limit) {
        return statsRepository.findByDepartmentIdAndReviewPeriodOrderByAverageScoreDesc(
                departmentId, period, PageRequest.of(0, limit));
    }
    public List<PerformanceStats> getTopEmployees(String period, int limit) {
        return statsRepository.findByScopeTypeAndReviewPeriodOrderByAverageScoreDesc(
                "EMPLOYEE", period, PageRequest.of(0, limit));
    }

    public List<PerformanceStats> getTopDepartments(String period, int limit) {
        return statsRepository.findByScopeTypeAndReviewPeriodOrderByAverageScoreDesc(
                "DEPARTMENT", period, PageRequest.of(0, limit));
    }
    @PostConstruct
    public void syncAllPerformanceStatsToIndex(){
        try{
            luceneIndexService.deleteAll("performanceStats");
            List<PerformanceStats> stats = getAllEmployeesStats("ALL");
            luceneIndexService.indexBatch("performanceStats",stats);
        } catch (IOException e) {
            logger.error("Lỗi khi đồng bộ lại index performance reviews", e);
        }
    }
}