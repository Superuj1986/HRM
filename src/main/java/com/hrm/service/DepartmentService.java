package com.hrm.service;

import com.hrm.dto.DepartmentRequest;
import com.hrm.kafka.producer.DepartmentProducer;
import com.hrm.kafka.producer.PositionProducer;
import com.hrm.model.Department;
import com.hrm.model.Employee;
import com.hrm.model.Position;
import com.hrm.repository.DepartmentRepository;
import com.hrm.repository.EmployeeRepository;
import com.hrm.repository.PositionRepository;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;





@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final LuceneIndexService luceneIndexService;
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final DepartmentProducer departmentProducer;
    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    @Autowired
    public DepartmentService(DepartmentRepository departmentRepository, LuceneIndexService luceneIndexService,
                             EmployeeRepository employeeRepository, PositionRepository positionRepository, DepartmentProducer departmentProducer) {
        this.departmentRepository = departmentRepository;
        this.luceneIndexService = luceneIndexService;
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
        this.departmentProducer = departmentProducer;
    }

    public Department createDepartment(DepartmentRequest dto) {
        Department department = new Department();
        department.setName(dto.getName());
        department.setDescription(dto.getDescription());

        if (dto.getManagerId() != null) {
            department.setManagerId(dto.getManagerId());
        }

        if (dto.getPositionIds() != null && !dto.getPositionIds().isEmpty()) {
            List<Position> positions = positionRepository.findAllById(dto.getPositionIds());
            department.setPositions(positions);
        }

        Department saved = departmentRepository.save(department);
        try {
            luceneIndexService.index("departments", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm department vào index", e);
        }
        return saved;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(String id) {
        return departmentRepository.findById(id).orElse(null);
    }

    public List<Department> getDepartmentsByPosition(String id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vị trí với ID: " + id));
        return departmentRepository.findByPositionsContaining(position); // ✅ đúng kiểu
    }

    public Department updateDepartment(String id, DepartmentRequest dto) {
        return departmentRepository.findById(id).map(dep -> {
            if (dto.getName() != null && !dto.getName().isEmpty()) {
                dep.setName(dto.getName());
            }
            if (dto.getDescription() != null && !dto.getDescription().isEmpty()) {
                dep.setDescription(dto.getDescription());
            }
            if (dto.getManagerId() != null) {
                dep.setManagerId(dto.getManagerId());
            }
            if (dto.getPositionIds() != null && !dto.getPositionIds().isEmpty()) {
                List<Position> positions = positionRepository.findAllById(dto.getPositionIds());
                dep.setPositions(new ArrayList<>(positions));
            }

            Department saved = departmentRepository.save(dep);
            try {
                luceneIndexService.index("departments", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index department", e);
                throw new RuntimeException("Indexing failed", e);
            }
            return saved;
        }).orElse(null);
    }

    public void deleteDepartment(String id) {
        departmentRepository.deleteById(id);
        try {
            luceneIndexService.delete("departments", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa index department", e);
        }
        departmentProducer.sendDepartmentDeleted(id);
    }

    public void bulkDelete(List<String> ids) {
        for (String id : ids) {
            departmentRepository.deleteById(id);
            try {
                luceneIndexService.delete("departments", id);
            } catch (IOException e) {
                logger.error("Lỗi khi xóa index department trong bulk delete", e);
            }
            departmentProducer.sendDepartmentDeleted(id);
        }
    }

    @PostConstruct
    public void syncAllDepartmentsToIndex() {
        try {
            luceneIndexService.deleteAll("departments");
        } catch (IOException e) {
            logger.error("Lỗi khi xóa toàn bộ index departments", e);
            return;
        }

        List<Department> departments = getAllDepartments();
        for (Department d : departments) {
            try {
                luceneIndexService.index("departments", d);
            } catch (IOException e) {
                logger.error("Lỗi khi index department", e);
            }
        }
    }
}