package com.hrm.repository;
import com.hrm.model.TaskAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;

@Repository
public interface TaskAssignmentRepository extends MongoRepository<TaskAssignment, String>{
    List<TaskAssignment> findByEmployeeId(String employeeId);
    List<TaskAssignment> findByEmployeeIdAndPeriod(String employeeId, YearMonth period);
    void deleteByKpiId(String kpiId);
}
