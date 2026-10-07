package com.hrm.repository;
import com.hrm.model.TaskMaster;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskMasterRepository extends MongoRepository<TaskMaster, String> {
    List<TaskMaster> findByStatus(String status);
    List<TaskMaster> findByIdIn(List<String> ids);
}
