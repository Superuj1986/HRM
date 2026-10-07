package com.hrm.repository;

import com.hrm.model.OrganizationalTree;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationTreeRepository extends MongoRepository<OrganizationalTree, String> {
    List<OrganizationalTree> findByParentId(String parentId);

    @Query("{ 'parentId': null }")
    List<OrganizationalTree> findRoots();

    @Query("{ 'ancestors': ?0 }")
    List<OrganizationalTree> findDescendants(String ancestorId);

    @Query("{ 'ancestors': { $in: ?0 } }")
    List<OrganizationalTree> findByAncestorsIn(List<String> ancestorIds);


    @Query("{ 'path': { $regex: ?0 } }")
    List<OrganizationalTree> findByPathRegex(String regex);

    Optional<OrganizationalTree> findByCode(String code);

    List<OrganizationalTree> findByStatus(OrganizationalTree.PositionStatus status);

    long countByStatus(OrganizationalTree.PositionStatus status);

    long countByParentId(String parentId);
}
