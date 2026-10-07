package com.hrm.service;

import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.TaskAssignment;
import com.hrm.repository.TaskAssignmentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import com.hrm.model.TaskMaster;
import com.hrm.repository.TaskMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskMasterService {
    private final TaskMasterRepository TaskMasterRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(TaskMasterService.class);

    @Autowired
    public TaskMasterService(TaskMasterRepository TaskMasterRepository,
                             TaskAssignmentRepository taskAssignmentRepository,
                             LuceneIndexService luceneIndexService) {
        this.TaskMasterRepository = TaskMasterRepository;
        this.taskAssignmentRepository = taskAssignmentRepository;
        this.luceneIndexService = luceneIndexService;
    }

    public TaskMaster createKPIMaster(TaskMaster kpi) {
        // Validation
        if (kpi.getName() == null || kpi.getName().trim().isEmpty()) {
            throw new RuntimeException("Tên công việc không được để trống");
        }
        if (kpi.getType() == null || kpi.getType().trim().isEmpty()) {
            throw new RuntimeException("Loại công việc không được để trống");
        }
        if (kpi.getScoringType() == null || kpi.getScoringType().trim().isEmpty()) {
            throw new RuntimeException("Phương pháp đánh giá không được để trống");
        }
        
        kpi.setStatus("active");
        kpi.setCreatedAt(LocalDateTime.now());
        kpi.setUpdatedAt(LocalDateTime.now());
        
        TaskMaster saved = TaskMasterRepository.save(kpi);
        
        try{
            luceneIndexService.index("task_master", saved);
        }
        catch (IOException e) {
            logger.error("Lỗi khi thêm tác vụ vào index", e);
            // Không throw exception để không làm fail toàn bộ operation
        }
        
        return saved;
    }
    public List<TaskMaster> getAllKPIMasters() {
        return TaskMasterRepository.findAll();
    }
    public Optional<TaskMaster> getSingleKPIMaster(String id) {
        return TaskMasterRepository.findById(id);
    }
    public TaskMaster updateKpi(String id, TaskMaster kpi) {
        return TaskMasterRepository.findById(id).map(k -> {

            if (kpi.getName() != null && !kpi.getName().isEmpty())
                k.setName(kpi.getName());

            if (kpi.getDescription() != null && !kpi.getDescription().isEmpty())
                k.setDescription(kpi.getDescription());

            if (kpi.getType() != null && !kpi.getType().isEmpty())
                k.setType(kpi.getType());

            if (kpi.getScoringType() != null && !kpi.getScoringType().isEmpty())
                k.setScoringType(kpi.getScoringType());

            if (kpi.getUnit() != null && !kpi.getUnit().isEmpty())
                k.setUnit(kpi.getUnit());

            if (kpi.getStatus() != null && !kpi.getStatus().isEmpty())
                k.setStatus(kpi.getStatus());

            k.setUpdatedAt(LocalDateTime.now());
            TaskMaster saved = TaskMasterRepository.save(k);
            try{
                luceneIndexService.index("task_master",saved);
            } catch (IOException e) {
                logger.error("Lỗi khi sửa tác vụ", e);
            }

            return saved;
        }).orElseThrow(() -> new RuntimeException("KPI not found: " + id));
    }
    public void deleteKpi(String id) {
        TaskMasterRepository.deleteById(id);
        taskAssignmentRepository.deleteByKpiId(id);
        try{
            luceneIndexService.delete("task_master",id);
        }catch (IOException e){
            logger.error("Lỗi khi xóa tác vụ", e);
        }
    }
    public void bulkDelete(List<String> ids){
        for (String id: ids){
            TaskMasterRepository.deleteById(id);
            taskAssignmentRepository.deleteByKpiId(id);
            try{
                luceneIndexService.delete("task_master",id);
            }catch (IOException e){
                logger.error("Lỗi khi xóa tác vụ", e);
            }
        }
    }
    @PostConstruct
    public void SyncAllTaskMasterToIndex(){
        try{
            luceneIndexService.deleteAll("task_master");
        }catch (IOException e){
            logger.error("Lỗi khi xóa toàn bộ index tác vụ", e);
        }
        List<TaskMaster> taskMasters = TaskMasterRepository.findAll();
        for (TaskMaster taskMaster: taskMasters) {
            try{
                luceneIndexService.index("task_master",taskMaster);
            }catch (IOException ex){
                logger.error("Lỗi khi index nhân viên ID: " + taskMaster.getId(), ex);
            }
        }
    }
}
