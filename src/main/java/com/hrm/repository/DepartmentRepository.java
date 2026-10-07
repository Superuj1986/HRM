package com.hrm.repository;

import com.hrm.model.Department;
import com.hrm.model.Position;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DepartmentRepository extends MongoRepository<Department, String> {
    List<Department> findByPositionsContaining(Position position);
    List<Department> findByPositions_Id(String positionId);
}
