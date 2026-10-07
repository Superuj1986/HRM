package com.hrm.service;

import com.hrm.dto.*;
import com.hrm.model.Department;
import com.hrm.model.Employee;
import com.hrm.model.PerformanceStats;
import com.hrm.repository.*;
import org.bson.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ContractRepository contractRepository;
    private final PerformanceStatsRepository statsRepository;
    private final MongoTemplate mongoTemplate;

    public DashboardService(EmployeeRepository employeeRepository,
                            DepartmentRepository departmentRepository,
                            ContractRepository contractRepository,
                            PerformanceStatsRepository statsRepository,
                            MongoTemplate mongoTemplate) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.contractRepository = contractRepository;
        this.statsRepository = statsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public DashboardSummaryResponse getDashboardSummary() {
        long totalEmployees = employeeRepository.count();
        long totalDepartments = departmentRepository.count();
        long totalContracts = contractRepository.count();

        long activeEmployees = employeeRepository.findAll().stream()
                .filter(emp -> "ACTIVE".equals(emp.getStatus()))
                .count();
        long inactiveEmployees = totalEmployees - activeEmployees;
        double turnoverRate = totalEmployees > 0 ? (double) inactiveEmployees / totalEmployees * 100 : 0.0;

        return new DashboardSummaryResponse(
                totalEmployees,
                totalDepartments,
                totalContracts,
                turnoverRate,
                activeEmployees,
                inactiveEmployees
        );
    }

    public List<EmployeeDistributionResponse> getEmployeeDistribution() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.lookup("departments", "departmentId", "_id", "department"),
                Aggregation.unwind("department", true),
                Aggregation.group("department.name").count().as("count"),
                Aggregation.project("count")
                        .and("_id").as("departmentName")
                        .andExclude("_id")
        );

        List<Document> results = mongoTemplate.aggregate(aggregation, "employees", Document.class).getMappedResults();
        long totalEmployees = employeeRepository.count();

        return results.stream()
                .map(doc -> {
                    String name = doc.getString("departmentName");
                    long count = doc.getLong("count");
                    double percentage = totalEmployees > 0 ? (double) count / totalEmployees * 100 : 0.0;
                    return new EmployeeDistributionResponse(null, name, count, percentage, null);
                })
                .collect(Collectors.toList());
    }

    public List<KpiTrendResponse> getKpiTrends() {
        List<PerformanceStats> allStats = statsRepository.findAll();

        Map<String, List<PerformanceStats>> statsByPeriod = allStats.stream()
                .filter(s -> s.getReviewPeriod() != null)
                .collect(Collectors.groupingBy(PerformanceStats::getReviewPeriod));

        return statsByPeriod.entrySet().stream()
                .map(entry -> {
                    String period = entry.getKey();
                    List<PerformanceStats> periodStats = entry.getValue();

                    double averageScore = periodStats.stream()
                            .mapToDouble(PerformanceStats::getAverageScore)
                            .average()
                            .orElse(0.0);

                    long reviewCount = periodStats.stream()
                            .mapToLong(PerformanceStats::getReviewCount)
                            .sum();

                    return new KpiTrendResponse(period, averageScore, reviewCount, "stable");
                })
                .sorted((a, b) -> b.getPeriod().compareTo(a.getPeriod()))
                .limit(6)
                .collect(Collectors.toList());
    }

    public List<ExpiringContractResponse> getExpiringContracts() {
        LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);

        return contractRepository.findAll().stream()
                .filter(contract -> contract.getEndDate() != null &&
                        contract.getEndDate().isBefore(thirtyDaysFromNow) &&
                        contract.getEndDate().isAfter(LocalDate.now()))
                .map(contract -> {
                    String employeeName = contract.getEmployee() != null ?
                            contract.getEmployee().getName() : "Unknown";
                    LocalDate endDate = contract.getEndDate();
                    long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), endDate);

                    return new ExpiringContractResponse(
                            contract.getId(),
                            employeeName,
                            contract.getEmployee() != null ? contract.getEmployee().getId() : null,
                            Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                            daysUntilExpiry,
                            contract.getContractType() != null ? contract.getContractType() : "UNKNOWN"
                    );
                })
                .sorted(Comparator.comparing(ExpiringContractResponse::getDaysUntilExpiry))
                .collect(Collectors.toList());
    }

    public List<EmployeeDistributionResponse> getTop3Employees(String period, int limit) {
        List<PerformanceStats> statsList = statsRepository
                .findByScopeTypeAndReviewPeriodOrderByAverageScoreDesc(
                        "EMPLOYEE", period, PageRequest.of(0, limit));
        List<String> employeeIds = statsList.stream()
                .map(PerformanceStats::getEmployeeId)
                .toList();
        List<Employee> employees = employeeRepository.findAllById(employeeIds);
        long totalReviews = statsList.stream()
                .mapToLong(stat -> stat.getReviewCount() != null ? stat.getReviewCount() : 0)
                .sum();
        Map<String, String> employeeNameMap = employees.stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getName));

        return statsList.stream()
                .map(stat -> new EmployeeDistributionResponse(
                        stat.getEmployeeId(),
                        employeeNameMap.getOrDefault(stat.getEmployeeId(), "Unknown"),
                        stat.getReviewCount(),
                        totalReviews > 0
                                ? (stat.getReviewCount() * 100.0 / totalReviews)
                                : 0.0,
                        stat.getAverageScore()
                ))
                .collect(Collectors.toList());
    }

    public List<EmployeeDistributionResponse> getTop3Departments(String period, int limit) {
        List<PerformanceStats> statsList = statsRepository
                .findByScopeTypeAndReviewPeriodOrderByAverageScoreDesc(
                        "DEPARTMENT", period, PageRequest.of(0, limit));

        List<String> departmentIds = statsList.stream()
                .map(PerformanceStats::getDepartmentId)
                .toList();

        List<Department> departments = departmentRepository.findAllById(departmentIds);

        long totalReviews = statsList.stream()
                .mapToLong(stat -> stat.getReviewCount() != null ? stat.getReviewCount() : 0)
                .sum();

        Map<String, String> departmentNameMap = departments.stream()
                .collect(Collectors.toMap(Department::getId, Department::getName));

        return statsList.stream()
                .map(stat -> new EmployeeDistributionResponse(
                        stat.getDepartmentId(),
                        departmentNameMap.getOrDefault(stat.getDepartmentId(), "Unknown"),
                        stat.getReviewCount(),
                        totalReviews > 0
                                ? (stat.getReviewCount() * 100.0 / totalReviews)
                                : 0.0,
                        stat.getAverageScore()
                ))
                .collect(Collectors.toList());
    }
}