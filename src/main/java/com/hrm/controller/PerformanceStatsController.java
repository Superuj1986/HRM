package com.hrm.controller;
import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.PerformanceStats;
import com.hrm.service.PerformanceStatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class PerformanceStatsController {
    private final PerformanceStatsService statsService;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(PerformanceStatsController.class);

    public PerformanceStatsController(PerformanceStatsService statsService, LuceneIndexService luceneIndexService) {
        this.statsService = statsService;
        this.luceneIndexService = luceneIndexService;
    }
    @GetMapping("/employees/{id}")
    public PerformanceStats getEmployeeStats(
            @PathVariable String id,
            @RequestParam(defaultValue = "ALL") String period) {
        return statsService.getEmployeeStats(id, period);
    }

    @GetMapping("/departments/{id}")
    public PerformanceStats getDepartmentStats(
            @PathVariable String id,
            @RequestParam(defaultValue = "ALL") String period) {
        return statsService.getDepartmentStats(id, period);
    }

    @GetMapping("/employees")
    public List<PerformanceStats> getAllEmployeesStats(@RequestParam(defaultValue = "ALL") String period) {
        return statsService.getAllEmployeesStats(period);
    }

    @GetMapping("/departments")
    public List<PerformanceStats> getAllDepartmentsStats(@RequestParam(defaultValue = "ALL") String period) {
        return statsService.getAllDepartmentsStats(period);
    }
    @GetMapping("/{departmentId}/employees")
    public List<PerformanceStats> getEmployeesInDepartmentStats(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = "ALL") String period) {
        return statsService.getEmployeesInDepartmentStats(departmentId, period);
    }

    @GetMapping("/{departmentId}/employees/top")
    public List<PerformanceStats> getTopEmployeesInDepartment(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = "ALL") String period,
            @RequestParam(defaultValue = "5") int limit) {
        return statsService.getTopEmployeesInDepartment(departmentId, period, limit);
    }

    @GetMapping("/employees/top")
    public List<PerformanceStats> getTopEmployees(
            @RequestParam(defaultValue = "ALL") String period,
            @RequestParam(defaultValue = "5") int limit) {
        return statsService.getTopEmployees(period, limit);
    }
    @GetMapping("/departments/top")
    public List<PerformanceStats> getTopDepartments(
            @RequestParam(defaultValue = "ALL") String period,
            @RequestParam(defaultValue = "5") int limit) {
        return statsService.getTopDepartments(period, limit);
    }
    @GetMapping("/search")
    public ResponseEntity<List<PerformanceStats>> searchPerformance(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit
    ){
        try{
            List<PerformanceStats> results = luceneIndexService.search("performanceStats",q,null,limit);
            logger.info("Tìm kiếm nhân viên với từ khóa '{}', kết quả : {}", q, results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e){
            logger.error("Lỗi khi tìm kiếm nhân viên với từ khóa: {}",q,e);
            return ResponseEntity.internalServerError().build();
        }
    }
}