package com.hrm.repository;
import com.hrm.model.KPIResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KPIResultRepository extends MongoRepository<KPIResult, String> {
    List<KPIResult> findByAssignmentId(String assignmentId);
}
