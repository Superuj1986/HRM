package com.hrm.controller;

import com.hrm.dto.DepartmentRequest;
import com.hrm.model.Department;
import com.hrm.service.DepartmentService;
import com.hrm.lucene.LuceneIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(DepartmentController.class);

    @Autowired
    public DepartmentController(DepartmentService departmentService, LuceneIndexService luceneIndexService) {
        this.departmentService = departmentService;
        this.luceneIndexService = luceneIndexService;
    }

    @PostMapping
    public ResponseEntity<Department> createDepartment(@RequestBody DepartmentRequest dto) {
        Department saved = departmentService.createDepartment(dto);
        logger.info("Tạo phòng ban mới với ID: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = departmentService.getAllDepartments();
        logger.info("Lấy danh sách toàn bộ phòng ban, tổng số: {}", departments.size());
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable String id) {
        Department dep = departmentService.getDepartmentById(id);
        if (dep == null) {
            logger.warn("Không tìm thấy phòng ban với ID: {}", id);
            return ResponseEntity.notFound().build();
        }
        logger.info("Lấy phòng ban theo ID: {}", id);
        return ResponseEntity.ok(dep);
    }

    @GetMapping("/by-position/{id}")
    public ResponseEntity<List<Department>> getDepartmentByPositionId(@PathVariable String id) {
        List<Department> deps = departmentService.getDepartmentsByPosition(id);
        logger.info("Lấy phòng ban theo chức vụ ID: {}, kết quả: {}", id, deps.size());
        return ResponseEntity.ok(deps);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartment(
            @PathVariable String id,
            @RequestBody DepartmentRequest dto) {

        Department updated = departmentService.updateDepartment(id, dto);
        if (updated == null) {
            logger.warn("Không tìm thấy phòng ban để cập nhật. ID: {}", id);
            return ResponseEntity.notFound().build();
        }
        logger.info("Cập nhật phòng ban với ID: {}", id);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable String id) {
        departmentService.deleteDepartment(id);
        logger.info("Xóa phòng ban với ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            logger.warn("Yêu cầu xóa phòng ban nhưng danh sách ID rỗng");
            return ResponseEntity.noContent().build();
        }
        departmentService.bulkDelete(ids);
        logger.info("Xóa hàng loạt phòng ban, số lượng: {}", ids.size());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartment(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Department> results = luceneIndexService.search("departments", q, null, limit);
            logger.info("Tìm kiếm phòng ban với từ khóa '{}', kết quả: {}", q, results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Lỗi khi tìm kiếm phòng ban với từ khóa: {}", q, e);
            return ResponseEntity
                    .internalServerError()
                    .body(Collections.singletonList(
                            new Department("error", e.getMessage(), null, null , Collections.emptyList())
                    ));
        }
    }
}