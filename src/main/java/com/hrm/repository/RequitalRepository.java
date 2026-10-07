package com.hrm.repository;

import com.hrm.model.Requital;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RequitalRepository extends MongoRepository<Requital, String> {
    List<Requital> findByEmployeeId(String employeeId);
    List<Requital> findByEmployeeIdAndPeriod(String employeeId, String period);
    List<Requital> findByEmployee_IdInAndPeriod(List<String> employeeIds, String period);
}
