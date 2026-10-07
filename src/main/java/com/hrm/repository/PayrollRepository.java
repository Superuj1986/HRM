package com.hrm.repository;

import com.hrm.model.Employee;
import com.hrm.model.Payroll;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends MongoRepository<Payroll, String> {
    boolean existsByEmployeeAndPeriod(Employee employee, String period);
    Optional<Payroll> findByEmployeeIdAndPeriod(String employeeId, String period);
    List<Payroll> findByEmployee_IdInAndPeriod(List<String> employeeIds, String period);
    List<Payroll> findByPeriod(String period);
}