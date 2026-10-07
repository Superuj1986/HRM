package com.hrm.service;

import com.hrm.dto.TopDepartmentScore;
import com.hrm.dto.TopEmployeeScore;
import com.hrm.repository.TaskScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskScoreService {
    private final TaskScoreRepository taskScoreRepository;

    @Autowired
    public TaskScoreService(TaskScoreRepository taskScoreRepository) {
        this.taskScoreRepository = taskScoreRepository;
    }

    public List<TopEmployeeScore> top5Month(String period) {
        return taskScoreRepository.top5ByMonth(period);
    }

    public List<TopEmployeeScore> top5Year(int year) {
        return taskScoreRepository.top5ByYear("^" + year + "-");
    }

    public List<TopEmployeeScore> top5AllTime() {
        return taskScoreRepository.top5AllTime();
    }

    public List<TopEmployeeScore> rankingByMonth(String period) {
        return taskScoreRepository.aggregateByMonth(period);
    }

    public List<TopEmployeeScore> rankingByYear(int year) {
        return taskScoreRepository.aggregateByYear("^" + year + "-");
    }

    public List<TopEmployeeScore> rankingAllTime() {
        return taskScoreRepository.aggregateAllTime();
    }

    // 1. Top 5 Phòng ban
    public List<TopDepartmentScore> top5DeptMonth(String period) {
        return taskScoreRepository.top5DeptByMonth(period);
    }

    public List<TopDepartmentScore> top5DeptYear(int year) {
        return taskScoreRepository.top5DeptByYear("^" + year + "-");
    }

    public List<TopDepartmentScore> top5DeptAllTime() {
        return taskScoreRepository.top5DeptAllTime();
    }

    // 2. Thống kê tất cả Phòng ban (Ranking)
    public List<TopDepartmentScore> rankingDeptByMonth(String period) {
        return taskScoreRepository.aggregateDeptByMonth(period);
    }

    public List<TopDepartmentScore> rankingDeptByYear(int year) {
        return taskScoreRepository.aggregateDeptByYear("^" + year + "-");
    }

    public List<TopDepartmentScore> rankingDeptAllTime() {
        return taskScoreRepository.aggregateDeptAllTime();
    }
}