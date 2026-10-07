package com.hrm.controller;

import com.hrm.dto.RequitalRequest;
import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.Requital;
import com.hrm.service.RequitalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/requitals")
public class RequitalController {
    private final RequitalService requitalService;
    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    private final LuceneIndexService luceneIndexService;

    @Autowired
    public RequitalController(RequitalService requitalService, LuceneIndexService luceneIndexService) {
        this.requitalService = requitalService;
        this.luceneIndexService = luceneIndexService;
    }

    @PostMapping
    public ResponseEntity<Requital> createRequital(@RequestBody RequitalRequest req) {
        Requital saved = requitalService.createRequital(req);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Requital>> getAllRequitals() {
        return ResponseEntity.ok(requitalService.getAllRequitals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Requital> getRequitalById(@PathVariable String id) {
        return requitalService.getRequitalById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Requital>> getByEmployee(
            @PathVariable String employeeId,
            @RequestParam(required = false) String period) {
        if (period != null) {
            return ResponseEntity.ok(requitalService.getRequitalsByEmployeeAndPeriod(employeeId, period));
        }
        return ResponseEntity.ok(requitalService.getRequitalsByEmployee(employeeId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Requital> updateRequital(@PathVariable String id,
                                                   @RequestBody RequitalRequest req) {
        Requital updated = requitalService.updateRequital(id, req);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequital(@PathVariable String id) {
        requitalService.deleteRequital(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Requital>> searchRequital(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit){
        try{
            List<Requital> results = luceneIndexService.search("requitals",q,null,limit);
            logger.info("Tìm kiếm nhân viên với từ khóa '{}', kết quá: {}", q, results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e){
            logger.error("Lỗi khi tìm kiếm nhân viên với từ khóa: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
