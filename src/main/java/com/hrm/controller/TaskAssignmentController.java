package com.hrm.controller;

import com.hrm.dto.DetailedKPIAssignmentDTO;
import com.hrm.dto.TaskAssignmentDetailDTO;
import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.TaskAssignment;
import com.hrm.service.TaskAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kpi-assignment")
public class TaskAssignmentController {
    private final TaskAssignmentService taskAssignmentService;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(TaskAssignmentController.class);

    @Autowired
    public TaskAssignmentController(TaskAssignmentService taskAssignmentService, LuceneIndexService luceneIndexService) {
        this.taskAssignmentService = taskAssignmentService;
        this.luceneIndexService = luceneIndexService;
    }
    @PostMapping("/assign")
    public ResponseEntity<TaskAssignment> assignKPI(@RequestBody TaskAssignment assignment) {
        TaskAssignment instance = taskAssignmentService.assignKPIToEmployee(assignment);
        return ResponseEntity.ok(instance);
    }
    @GetMapping
    public ResponseEntity<List<TaskAssignmentDetailDTO>> getAllTasks() {
        List<TaskAssignmentDetailDTO> result = taskAssignmentService.getAllTasks();
        return ResponseEntity.ok(result);
    }
    @GetMapping("/detailed-assignment/{employeeId}")
    public List<DetailedKPIAssignmentDTO> getKPIsByEmployee(@PathVariable String employeeId) {
        return taskAssignmentService.getKPIsByEmployeeId(employeeId);
    }
    @PutMapping("/{id}")
    public ResponseEntity<TaskAssignment> updateKPI(@PathVariable String id, @RequestBody TaskAssignment taskAssignment) {
        TaskAssignment a = taskAssignmentService.updateKPIAssignment(id, taskAssignment);
        return ResponseEntity.ok(a);
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<TaskAssignment> updateActualScore(@PathVariable String id, @RequestParam Double actualScore) {
        TaskAssignment a = taskAssignmentService.updateActualScore(id, actualScore);
        return ResponseEntity.ok(a);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTaskAssignment(@PathVariable String id){
        taskAssignmentService.deleteTaskAssignment(id);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids){
        taskAssignmentService.bulkDelete(ids);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/search")
    public ResponseEntity<List<TaskAssignment>> searchTaskAssignment(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit){
        try{
            List<TaskAssignment> results = luceneIndexService.search("task_assignment",q,null,limit);
            logger.info("Tìm kiếm giao viec với từ khóa '{}', kết quả: {}", q, results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e){
            logger.error("Lỗi khi tìm kiếm giao viec với từ khóa: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}