package com.hrm.repository;

import com.hrm.model.Employee;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import org.bson.Document;
import java.util.List;

@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {

    void deleteByIdIn(List<String> ids);
    List<Employee> findByDepartmentId(String departmentId);
    List<Employee> findByPositionId(String positionId);
    List<Employee> findByDepartmentIdAndStatus(String departmentId, String status);
}