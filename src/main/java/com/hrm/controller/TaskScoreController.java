package com.hrm.controller;

import com.hrm.dto.TopEmployeeScore;
import com.hrm.dto.TopDepartmentScore;
import com.hrm.service.TaskScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kpi-report")
public class TaskScoreController {
    public final TaskScoreService taskScoreService;

    @Autowired
    public TaskScoreController(TaskScoreService taskScoreService) {
        this.taskScoreService = taskScoreService;
    }

    @GetMapping("/employee-top5/month")
    public List<TopEmployeeScore> top5ByMonth(@RequestParam String period) {
        return taskScoreService.top5Month(period);
    }

    @GetMapping("/employee-top5/year")
    public List<TopEmployeeScore> top5ByYear(@RequestParam int year) {
        return taskScoreService.top5Year(year);
    }

    @GetMapping("/employee-top5/all-time")
    public List<TopEmployeeScore> top5AllTime() {
        return taskScoreService.top5AllTime();
    }

    @GetMapping("/all-employee/month")
    public List<TopEmployeeScore> rankingByMonth(@RequestParam String period) {
        return taskScoreService.rankingByMonth(period);
    }

    @GetMapping("/all-employee/year")
    public List<TopEmployeeScore> rankingByYear(@RequestParam int year) {
        return taskScoreService.rankingByYear(year);
    }

    @GetMapping("/all-employee/all-time")
    public List<TopEmployeeScore> rankingAllTime() {
        return taskScoreService.rankingAllTime();
    }
    @GetMapping("/department-top5/month")
    public List<TopDepartmentScore> top5DeptByMonth(@RequestParam String period) {
        return taskScoreService.top5DeptMonth(period);
    }

    @GetMapping("/department-top5/year")
    public List<TopDepartmentScore> top5DeptByYear(@RequestParam int year) {
        return taskScoreService.top5DeptYear(year);
    }

    @GetMapping("/department-top5/all-time")
    public List<TopDepartmentScore> top5DeptAllTime() {
        return taskScoreService.top5DeptAllTime();
    }

    // --- Tất cả Phòng ban (Ranking) ---
    @GetMapping("/all-department/month")
    public List<TopDepartmentScore> rankingDeptByMonth(@RequestParam String period) {
        return taskScoreService.rankingDeptByMonth(period);
    }

    @GetMapping("/all-department/year")
    public List<TopDepartmentScore> rankingDeptByYear(@RequestParam int year) {
        return taskScoreService.rankingDeptByYear(year);
    }

    @GetMapping("/all-department/all-time")
    public List<TopDepartmentScore> rankingDeptAllTime() {
        return taskScoreService.rankingDeptAllTime();
    }
}
