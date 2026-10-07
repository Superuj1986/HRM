package com.hrm.repository;

import com.hrm.model.Contract;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContractRepository extends MongoRepository<Contract, String> {
    @Query("{ 'employeeId': ?0, 'startDate': { $lte: ?1 }, $or: [ { 'endDate': null }, { 'endDate': { $gte: ?1 } } ] }")
    Optional<Contract> findActiveContractByEmployeeAndDate(String employeeId, Date date);
    List<Contract> findByEmployee_Id(String employeeId);
}
