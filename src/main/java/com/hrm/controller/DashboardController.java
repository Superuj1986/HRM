package com.hrm.controller;

import com.hrm.dto.DashboardSummaryResponse;
import com.hrm.dto.EmployeeDistributionResponse;
import com.hrm.dto.ExpiringContractResponse;
import com.hrm.dto.KpiTrendResponse;
import com.hrm.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // Tổng quan dashboard
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }

    // Phân bổ nhân viên theo phòng ban
    @GetMapping("/employee-distribution")
    public ResponseEntity<List<EmployeeDistributionResponse>> getEmployeeDistribution() {
        return ResponseEntity.ok(dashboardService.getEmployeeDistribution());
    }

    // Xu hướng KPI
    @GetMapping("/kpi-trends")
    public ResponseEntity<List<KpiTrendResponse>> getKpiTrends() {
        return ResponseEntity.ok(dashboardService.getKpiTrends());
    }

    // Hợp đồng sắp hết hạn
    @GetMapping("/expiring-contracts")
    public ResponseEntity<List<ExpiringContractResponse>> getExpiringContracts() {
        return ResponseEntity.ok(dashboardService.getExpiringContracts());
    }

    // Top 3 nhân viên (thay vì top 5)
    @GetMapping("/top3/employees")
    public ResponseEntity<List<EmployeeDistributionResponse>> getTopEmployees(
            @RequestParam(defaultValue = "ALL") String period,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(dashboardService.getTop3Employees(period, limit));
    }

    // Top 3 phòng ban (thay vì top 5)
    @GetMapping("/top3/departments")
    public ResponseEntity<List<EmployeeDistributionResponse>> getTopDepartments(
            @RequestParam(defaultValue = "ALL") String period,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(dashboardService.getTop3Departments(period, limit));
    }
}
