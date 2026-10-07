package com.hrm.service;

import com.hrm.dto.DetailedKPIAssignmentDTO;
import com.hrm.dto.TaskAssignmentDetailDTO;
import com.hrm.events.TaskResultRecordedEvent;
import com.hrm.kafka.producer.CalculationProducer;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.hrm.model.TaskMaster;
import com.hrm.model.TaskAssignment;
import com.hrm.repository.TaskMasterRepository;
import com.hrm.repository.TaskAssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskAssignmentService {
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final TaskMasterRepository taskMasterRepository;
    private final CalculationProducer calculationProducer;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(TaskAssignmentService.class);

    @Autowired
    public TaskAssignmentService(TaskAssignmentRepository taskAssignmentRepository,
                                 TaskMasterRepository taskMasterRepository,
                                 CalculationProducer calculationProducer,
                                 LuceneIndexService luceneIndexService) {
        this.taskAssignmentRepository = taskAssignmentRepository;
        this.taskMasterRepository = taskMasterRepository;
        this.calculationProducer = calculationProducer;
        this.luceneIndexService = luceneIndexService;
    }
    public TaskAssignment assignKPIToEmployee(TaskAssignment assignment){
        // Validation
        if (assignment.getKpiId() == null || assignment.getKpiId().trim().isEmpty()) {
            throw new RuntimeException("ID công việc KPI không được để trống");
        }
        if (assignment.getEmployeeId() == null || assignment.getEmployeeId().trim().isEmpty()) {
            throw new RuntimeException("ID nhân viên không được để trống");
        }
        if (assignment.getPeriod() == null || assignment.getPeriod().trim().isEmpty()) {
            throw new RuntimeException("Kỳ đánh giá không được để trống");
        }
        if (assignment.getDepartmentId() == null || assignment.getDepartmentId().trim().isEmpty()) {
            throw new RuntimeException("ID phòng ban không được để trống");
        }
        
        assignment.setStatus("assigned");
        assignment.setAssignedAt(LocalDateTime.now());
        TaskAssignment saved = taskAssignmentRepository.save(assignment);
        
        try{
            luceneIndexService.index("task_assignment", saved);
        }catch (IOException e){
            logger.error("Lỗi khi thêm mới giao việc vào index: ", e);
            // Không throw exception để không làm fail toàn bộ operation
        }
        return saved;
    }
    public List<TaskAssignmentDetailDTO> getAllTasks(){
        List<TaskAssignment> assignments = taskAssignmentRepository.findAll();
        if (assignments.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> kpiIds = assignments.stream()
                .map(TaskAssignment::getKpiId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<TaskMaster> masters = taskMasterRepository.findAllById(kpiIds);
        Map<String, TaskMaster> masterMap = masters.stream()
                .collect(Collectors.toMap(TaskMaster::getId, master -> master));
        return assignments.stream().map(assignment -> {
            TaskAssignmentDetailDTO dto = new TaskAssignmentDetailDTO();
            dto.setId(assignment.getId());
            dto.setEmployeeId(assignment.getEmployeeId());
            dto.setDepartmentId(assignment.getDepartmentId());
            dto.setPeriod(assignment.getPeriod());
            dto.setTargetValue(assignment.getTargetValue());
            dto.setActualValue(assignment.getActualValue());
            dto.setWeight(assignment.getWeight());
            dto.setStatus(assignment.getStatus());
            TaskMaster master = masterMap.get(assignment.getKpiId());
            dto.setTaskMaster(master); 
            
            return dto;
        }).collect(Collectors.toList());
    }
    public List<DetailedKPIAssignmentDTO> getKPIsByEmployeeId(String employeeId){
        List<TaskAssignment> assignments = taskAssignmentRepository.findByEmployeeId(employeeId);
        List<String> kpiIds = assignments.stream()
                .map(TaskAssignment::getKpiId)
                .toList();
        List<TaskMaster> kpis = taskMasterRepository.findByIdIn(kpiIds);
        Map<String, TaskMaster> kpiMap = kpis.stream()
                .collect(Collectors.toMap(TaskMaster::getId, k -> k));
        return assignments.stream()
                .map(a -> {
                    DetailedKPIAssignmentDTO dto = new DetailedKPIAssignmentDTO();
                    dto.setAssignmentId(a.getId());
                    dto.setEmployeeId(a.getEmployeeId());
                    dto.setKpi(kpiMap.get(a.getKpiId()));
                    dto.setPeriod(a.getPeriod());
                    dto.setWeight(a.getWeight());
                    dto.setStatus(a.getStatus());
                    dto.setAssignedAt(a.getAssignedAt());
                    return dto;
                })
                .toList();
    }
    public TaskAssignment updateKPIAssignment(String assignmentId, TaskAssignment dto) {
        TaskAssignment a = taskAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPIAssignment: " + assignmentId));

        if (dto.getKpiId() != null) a.setKpiId(dto.getKpiId());
        if (dto.getEmployeeId() != null) a.setEmployeeId(dto.getEmployeeId());
        if (dto.getDepartmentId() != null) a.setDepartmentId(dto.getDepartmentId());
        if (dto.getPeriod() != null) a.setPeriod(dto.getPeriod());
        if (dto.getTargetValue() != null) a.setTargetValue(dto.getTargetValue());
        if (dto.getWeight() != null) a.setWeight(dto.getWeight());
        if (dto.getStatus() != null) a.setStatus(dto.getStatus());

        TaskAssignment saved = taskAssignmentRepository.save(a);
        try{
            luceneIndexService.index("task_assignment",saved);
        }catch (IOException e){
            logger.error("Lỗi khi sửa giao viec", e);
        }
        return saved;
    }
    public TaskAssignment updateActualScore(String assignmentId, Double actualScore){
        TaskAssignment a = taskAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPIAssignment: " + assignmentId));
        a.setActualValue(actualScore);
        a.setRecordedAt(LocalDateTime.now());
        a.setStatus("Completed");
        TaskAssignment saved = taskAssignmentRepository.save(a);
        calculationProducer.sendKPICreated(
                new TaskResultRecordedEvent(
                        saved.getId(),
                        saved.getActualValue(),
                        saved.getRecordedAt()
                )
        );
        return saved;
    }
    public void deleteTaskAssignment(String id){
        taskAssignmentRepository.deleteById(id);
        try{
            luceneIndexService.delete("task_assignment",id);
        }catch (IOException e){
            logger.error("Loi khi xoa giao viec",e);
        }
    }
    public void bulkDelete(List<String> ids){
        for (String id : ids) {
            taskAssignmentRepository.deleteById(id);
            try{
                luceneIndexService.delete("task_assignment",id);
            }catch (IOException e){
                logger.error("Loi khi xoa giao viec",e);
            }
        }
    }
    @PostConstruct
    public void SyncAllTaskAssignmentToIndex(){
        try{
            luceneIndexService.deleteAll("task_assignment");
        }catch (IOException e){
            logger.error("Loi khi xoa giao viec",e);
        }
        List<TaskAssignment> assignments = taskAssignmentRepository.findAll();
        for (TaskAssignment assignment : assignments) {
            try{
                luceneIndexService.index("task_assignment",assignment);
            }catch (IOException e){
                logger.error("Loi khi index: " + assignment.getId(),e);
            }
        }
    }

}
