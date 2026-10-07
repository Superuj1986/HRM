package com.hrm.service;

import com.hrm.dto.EmployeeDetailResponse;
import com.hrm.dto.EmployeeRequest;
import com.hrm.events.EmployeeEvent;
import com.hrm.kafka.producer.EventProducer;
import com.hrm.model.*;
import com.hrm.repository.*;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final OrganizationTreeRepository organizationTreeRepository;
    private final LuceneIndexService luceneIndexService;
    private final ContractRepository contractRepository;
    private final RequitalRepository requitalRepository;
    private final EventProducer eventProducer;

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository,
                           ContractRepository contractRepository,
                           OrganizationTreeRepository organizationTreeRepository,
                           RequitalRepository requitalRepository,
                           LuceneIndexService luceneIndexService,
                           EventProducer eventProducer) {
        this.employeeRepository = employeeRepository;
        this.organizationTreeRepository = organizationTreeRepository;
        this.luceneIndexService = luceneIndexService;
        this.contractRepository = contractRepository;
        this.requitalRepository = requitalRepository;
        this.eventProducer = eventProducer;
    }

    public Employee createEmployee(EmployeeRequest req) {
        Employee emp = new Employee();
        emp.setName(req.getName());
        emp.setDob(req.getDob());
        emp.setGender(req.getGender());
        emp.setEmail(req.getEmail());
        emp.setPhone(req.getPhone());
        emp.setAddress(req.getAddress());
        emp.setStatus(req.getStatus());

        // set department
        if (req.getDepartmentId() != null) {
            emp.setDepartmentId(req.getDepartmentId());
            organizationTreeRepository.findById(req.getDepartmentId())
                    .filter(d -> d.getType() == OrganizationalTree.NodeType.DEPARTMENT)
                    .ifPresent(d -> emp.setDepartmentName(d.getName()));
        }

        // set position
        if (req.getPositionId() != null) {
            emp.setPositionId(req.getPositionId());
            organizationTreeRepository.findById(req.getPositionId())
                    .filter(p -> p.getType() == OrganizationalTree.NodeType.POSITION)
                    .ifPresent(p -> emp.setPositionName(p.getName()));
        }

        Employee saved = employeeRepository.save(emp);
        try {
            luceneIndexService.index("employees", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm employee", e);
        }
        EmployeeEvent event = EmployeeEvent.builder()
                .Id(saved.getId())
                .Name(saved.getName())
                .actorName("Superuj1234")
                .eventType("employee_created")
                .build();
        eventProducer.sendEmployeeEvent(event);
        return saved;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public EmployeeDetailResponse getEmployeeById(String id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Contract> contracts = contractRepository.findByEmployee_Id(id);
        List<Requital> requitals = requitalRepository.findByEmployeeId(id);

        List<Requital> rewards = requitals.stream()
                .filter(r -> r.getType() == Requital.Type.REWARD)
                .toList();

        List<Requital> disciplines = requitals.stream()
                .filter(r -> r.getType() == Requital.Type.DISCIPLINE)
                .toList();

        return EmployeeDetailResponse.builder()
                .employee(employee)
                .contracts(contracts)
                .rewards(rewards)
                .disciplines(disciplines)
                .departmentName(employee.getDepartmentName())
                .positionName(employee.getPositionName())
                .build();
    }

    public Employee updateEmployee(String id, EmployeeRequest req) {
        return employeeRepository.findById(id).map(emp -> {
            if (req.getName() != null && !req.getName().isEmpty()) emp.setName(req.getName());
            if (req.getAddress() != null && !req.getAddress().isEmpty()) emp.setAddress(req.getAddress());
            if (req.getDob() != null) emp.setDob(req.getDob());
            if (req.getPhone() != null && !req.getPhone().isEmpty()) emp.setPhone(req.getPhone());
            if (req.getGender() != null && !req.getGender().isEmpty()) emp.setGender(req.getGender());
            if (req.getEmail() != null && !req.getEmail().isEmpty()) emp.setEmail(req.getEmail());
            if (req.getStatus() != null && !req.getStatus().isEmpty()) emp.setStatus(req.getStatus());

            if (req.getDepartmentId() != null) {
                emp.setDepartmentId(req.getDepartmentId());
                organizationTreeRepository.findById(req.getDepartmentId())
                        .filter(d -> d.getType() == OrganizationalTree.NodeType.DEPARTMENT)
                        .ifPresent(d -> emp.setDepartmentName(d.getName()));
            }

            if (req.getPositionId() != null) {
                emp.setPositionId(req.getPositionId());
                organizationTreeRepository.findById(req.getPositionId())
                        .filter(p -> p.getType() == OrganizationalTree.NodeType.POSITION)
                        .ifPresent(p -> emp.setPositionName(p.getName()));
            }

            Employee saved = employeeRepository.save(emp);
            try {
                luceneIndexService.index("employees", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi sửa employee", e);
            }
            EmployeeEvent event = EmployeeEvent.builder()
                    .Id(saved.getId())
                    .Name(saved.getName())
                    .actorName("Superuj1234")
                    .eventType("employee_updated")
                    .build();
            eventProducer.sendEmployeeEvent(event);
            return saved;
        }).orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public void deleteEmployee(String id) {
        employeeRepository.deleteById(id);
        try {
            luceneIndexService.delete("employees", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa employee", e);
        }
        EmployeeEvent event = EmployeeEvent.builder()
                .Id(id)
                .Name(id)
                .actorName("Superuj1234")
                .eventType("employee_deleted")
                .build();
        eventProducer.sendEmployeeEvent(event);
    }

    public void bulkDelete(List<String> ids) {
        employeeRepository.deleteByIdIn(ids);
        for (String id : ids) {
            try {
                luceneIndexService.delete("employees", id);
            } catch (IOException e) {
                logger.error("Lỗi khi xóa employee", e);
            }
        }
    }

    // Get departments from OrganizationTree
    public List<OrganizationalTree> getDepartments() {
        return organizationTreeRepository.findAll().stream()
                .filter(node -> node.getType() == OrganizationalTree.NodeType.DEPARTMENT)
                .filter(node -> node.getStatus() == OrganizationalTree.PositionStatus.ACTIVE)
                .toList();
    }

    // Get positions from OrganizationTree
    public List<OrganizationalTree> getPositions() {
        return organizationTreeRepository.findAll().stream()
                .filter(node -> node.getType() == OrganizationalTree.NodeType.POSITION)
                .filter(node -> node.getStatus() == OrganizationalTree.PositionStatus.ACTIVE)
                .toList();
    }

    // Get positions by department ID
    public List<OrganizationalTree> getPositionsByDepartment(String departmentId) {
        return organizationTreeRepository.findByParentId(departmentId).stream()
                .filter(node -> node.getType() == OrganizationalTree.NodeType.POSITION)
                .filter(node -> node.getStatus() == OrganizationalTree.PositionStatus.ACTIVE)
                .toList();
    }

    // Get employees by position ID
    public List<Employee> getEmployeesByPosition(String positionId) {
        return employeeRepository.findAll().stream()
                .filter(emp -> positionId.equals(emp.getPositionId()))
                .toList();
    }

    // Get employees by department ID
    public List<Employee> getEmployeesByDepartment(String departmentId) {
        return employeeRepository.findAll().stream()
                .filter(emp -> departmentId.equals(emp.getDepartmentId()))
                .toList();
    }

    @PostConstruct
    public void syncAllEmployeesToIndex() {
        try {
            luceneIndexService.deleteAll("employees");
        } catch (IOException e) {
            logger.error("Lỗi khi xóa toàn bộ index nhân viên", e);
        }

        List<Employee> employees = employeeRepository.findAll();
        for (Employee e : employees) {
            try {
                luceneIndexService.index("employees", e);
            } catch (IOException ex) {
                logger.error("Lỗi khi index nhân viên ID: " + e.getId(), ex);
            }
        }
    }
}