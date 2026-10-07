package com.hrm.repository;

import com.hrm.model.Allowance;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AllowanceRepository extends MongoRepository<Allowance, String> {
}
