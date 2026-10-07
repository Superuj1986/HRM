package com.hrm.repository;

import com.hrm.dto.TopDepartmentScore;
import com.hrm.dto.TopEmployeeScore;
import com.hrm.model.TaskScore;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskScoreRepository extends MongoRepository<TaskScore, String> {
    //Thong ke top 5
    @Aggregation(pipeline = {
            "{ $match: { period: ?0 } }",
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> top5ByMonth(String period);

    @Aggregation(pipeline = {
            "{ $match: { period: { $regex: ?0 } } }",
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> top5ByYear(String yearRegex);

    @Aggregation(pipeline = {
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> top5AllTime();

    // --- Thống kê tất cả ---

    @Aggregation(pipeline = {
            "{ $match: { period: ?0 } }",
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> aggregateByMonth(String period);

    @Aggregation(pipeline = {
            "{ $match: { period: { $regex: ?0 } } }",
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> aggregateByYear(String yearRegex);

    @Aggregation(pipeline = {
            "{ $group: { _id: '$employeeId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { employeeObjectId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'employees', localField: 'employeeObjectId', foreignField: '_id', as: 'emp' } }",
            "{ $unwind: { path: '$emp', preserveNullAndEmptyArrays: true } }",
            "{ $project: { employeeId: '$_id', employeeName: '$emp.name', totalScore: 1, _id: 0 } }"
    })
    List<TopEmployeeScore> aggregateAllTime();

    //Thong ke phong ban
    @Aggregation(pipeline = {
            "{ $match: { period: ?0 } }",
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> top5DeptByMonth(String period);

    // 2. Top 5 Phòng ban theo Năm
    @Aggregation(pipeline = {
            "{ $match: { period: { $regex: ?0 } } }",
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> top5DeptByYear(String yearRegex);

    // 3. Top 5 Phòng ban toàn thời gian
    @Aggregation(pipeline = {
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $limit: 5 }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> top5DeptAllTime();

    // ------------------------------------------

    // 4. Thống kê tất cả Phòng ban theo Tháng (Ranking)
    @Aggregation(pipeline = {
            "{ $match: { period: ?0 } }",
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> aggregateDeptByMonth(String period);

    // 5. Thống kê tất cả Phòng ban theo Năm
    @Aggregation(pipeline = {
            "{ $match: { period: { $regex: ?0 } } }",
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> aggregateDeptByYear(String yearRegex);

    // 6. Thống kê tất cả Phòng ban toàn thời gian
    @Aggregation(pipeline = {
            "{ $group: { _id: '$departmentId', totalScore: { $sum: '$finalScore' } } }",
            "{ $sort: { totalScore: -1 } }",
            "{ $addFields: { deptObjId: { $toObjectId: '$_id' } } }",
            "{ $lookup: { from: 'organization_tree', localField: 'deptObjId', foreignField: '_id', pipeline: [{ $match: { type: 'DEPARTMENT' } }], as: 'org' } }",
            "{ $unwind: { path: '$org', preserveNullAndEmptyArrays: true } }",
            "{ $project: { departmentId: '$_id', departmentName: '$org.name', totalScore: 1, _id: 0 } }"
    })
    List<TopDepartmentScore> aggregateDeptAllTime();
}
