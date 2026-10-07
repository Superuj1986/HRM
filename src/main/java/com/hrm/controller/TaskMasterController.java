package com.hrm.controller;

import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.TaskMaster;
import com.hrm.service.TaskMasterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/kpi-master")
public class TaskMasterController {
    private final TaskMasterService kpimasterService;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(TaskMasterController.class);

    @Autowired
    public TaskMasterController(TaskMasterService kpimasterService,
                                LuceneIndexService luceneIndexService) {
        this.kpimasterService = kpimasterService;
        this.luceneIndexService = luceneIndexService;
    }
    @PostMapping
    public TaskMaster createKPIMaster(@RequestBody TaskMaster kpimaster) {
        return kpimasterService.createKPIMaster(kpimaster);
    }
    @GetMapping
    public List<TaskMaster> getAllKPIMasters() {
        return kpimasterService.getAllKPIMasters();
    }
    @GetMapping("/{id}")
    public Optional<TaskMaster> getKPIMasterById(@PathVariable String id) {
        return kpimasterService.getSingleKPIMaster(id);
    }
    @PutMapping("/{id}")
    public ResponseEntity<TaskMaster> updateKpiMaster(@PathVariable String id, @RequestBody TaskMaster kpimaster) {
        TaskMaster updated = kpimasterService.updateKpi(id, kpimaster);
        return ResponseEntity.ok(updated);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKpiMaster(@PathVariable String id) {
        kpimasterService.deleteKpi(id);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids) {
        kpimasterService.bulkDelete(ids);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/search")
    public ResponseEntity<List<TaskMaster>> searchTaskMaster(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit){
        try{
            List<TaskMaster> results = luceneIndexService.search("task_master",q,null,limit);
            logger.info("Tìm kiếm tác vụ với từ khóa '{}', kết quả: {}",q,results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e) {
            logger.error("Lỗi khi tìm kiếm tác vụ với từ khóa: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
