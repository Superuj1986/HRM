package com.hrm.controller;

import com.hrm.dto.EmployeeDetailResponse;
import com.hrm.dto.EmployeeRequest;
import com.hrm.model.Employee;
import com.hrm.model.OrganizationalTree;
import com.hrm.service.EmployeeService;
import com.hrm.lucene.LuceneIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    public EmployeeController(EmployeeService employeeService, LuceneIndexService luceneIndexService) {
        this.employeeService = employeeService;
        this.luceneIndexService = luceneIndexService;
    }

    // --- Lấy danh sách nhân viên kèm tên phòng ban & vị trí ---
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        logger.info("Lấy danh sách toàn bộ nhân viên , tổng số: {}", employees.size());
        return ResponseEntity.ok(employees);
    }

    // --- Lấy chi tiết nhân viên theo ID ---
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDetailResponse> getEmployeeById(@PathVariable String id) {
        try {
            EmployeeDetailResponse response = employeeService.getEmployeeById(id);
            logger.info("Lấy nhân viên theo ID: {}", id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.warn("Không tìm thấy nhân viên với ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- Tạo mới nhân viên ---
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeRequest req) {
        Employee saved = employeeService.createEmployee(req);
        logger.info("Tạo nhân viên mới với ID: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    // --- Cập nhật nhân viên ---
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable String id,
                                                   @RequestBody EmployeeRequest req) {
        try {
            Employee updated = employeeService.updateEmployee(id, req);
            logger.info("Cập nhật nhân viên với ID: {}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            logger.warn("Không tìm thấy nhân viên để cập nhật. ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- Xóa nhân viên theo ID ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable String id) {
        employeeService.deleteEmployee(id);
        logger.info("Xóa nhân viên với ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    // --- Xóa nhiều nhân viên ---
    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            logger.warn("Yêu cầu xóa nhân viên nhưng danh sách ID rỗng");
            return ResponseEntity.badRequest().build();
        }
        employeeService.bulkDelete(ids);
        logger.info("Xóa hàng loạt nhân viên, số lượng: {}", ids.size());
        return ResponseEntity.noContent().build();
    }

    // --- Tìm kiếm bằng Lucene ---
    @GetMapping("/search")
    public ResponseEntity<List<Employee>> searchEmployees(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Employee> results = luceneIndexService.search("employees", q, null, limit);
            logger.info("Tìm kiếm nhân viên với từ khóa '{}', kết quả: {}", q, results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Lỗi khi tìm kiếm nhân viên với từ khóa: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // --- Lấy danh sách phòng ban từ OrganizationTree ---
    @GetMapping("/departments")
    public ResponseEntity<List<OrganizationalTree>> getDepartments() {
        List<OrganizationalTree> departments = employeeService.getDepartments();
        logger.info("Lấy danh sách phòng ban từ OrganizationTree, số lượng: {}", departments.size());
        return ResponseEntity.ok(departments);
    }

    // --- Lấy danh sách vị trí từ OrganizationTree ---
    @GetMapping("/positions")
    public ResponseEntity<List<OrganizationalTree>> getPositions() {
        List<OrganizationalTree> positions = employeeService.getPositions();
        logger.info("Lấy danh sách vị trí từ OrganizationTree, số lượng: {}", positions.size());
        return ResponseEntity.ok(positions);
    }

    // --- Lấy danh sách vị trí theo phòng ban ---
    @GetMapping("/positions/by-department/{departmentId}")
    public ResponseEntity<List<OrganizationalTree>> getPositionsByDepartment(@PathVariable String departmentId) {
        List<OrganizationalTree> positions = employeeService.getPositionsByDepartment(departmentId);
        logger.info("Lấy danh sách vị trí theo phòng ban ID: {}, số lượng: {}", departmentId, positions.size());
        return ResponseEntity.ok(positions);
    }

    // --- Lấy danh sách nhân viên theo vị trí ---
    @GetMapping("/by-position/{positionId}")
    public ResponseEntity<List<Employee>> getEmployeesByPosition(@PathVariable String positionId) {
        List<Employee> employees = employeeService.getEmployeesByPosition(positionId);
        logger.info("Lấy danh sách nhân viên theo vị trí ID: {}, số lượng: {}", positionId, employees.size());
        return ResponseEntity.ok(employees);
    }

    // --- Lấy danh sách nhân viên theo phòng ban ---
    @GetMapping("/by-department/{departmentId}")
    public ResponseEntity<List<Employee>> getEmployeesByDepartment(@PathVariable String departmentId) {
        List<Employee> employees = employeeService.getEmployeesByDepartment(departmentId);
        logger.info("Lấy danh sách nhân viên theo phòng ban ID: {}, số lượng: {}", departmentId, employees.size());
        return ResponseEntity.ok(employees);
    }
}