package com.hrm.service;

import com.hrm.dto.RequitalRequest;
import com.hrm.model.Requital;
import com.hrm.model.Employee;
import com.hrm.repository.RequitalRepository;
import com.hrm.repository.EmployeeRepository;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class RequitalService {
    private final RequitalRepository requitalRepository;
    private final EmployeeRepository employeeRepository;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(RequitalService.class);

    @Autowired
    public RequitalService(RequitalRepository requitalRepository,
                           EmployeeRepository employeeRepository, LuceneIndexService luceneIndexService) {
        this.requitalRepository = requitalRepository;
        this.employeeRepository = employeeRepository;
        this.luceneIndexService = luceneIndexService;
    }

    public Requital createRequital(RequitalRequest req) {
        Employee emp = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));

        Requital requital = Requital.builder()
                .employee(emp)
                .reason(req.getReason())
                .amount(req.getAmount())
                .date(req.getDate())
                .period(req.getPeriod())
                .type(req.getType())
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        Requital saved = requitalRepository.save(requital);

        try {
            luceneIndexService.index("requitals", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm requital vào index", e);
        }

        return saved;
    }

    public List<Requital> getAllRequitals() {
        return requitalRepository.findAll();
    }

    public Optional<Requital> getRequitalById(String id) {
        return requitalRepository.findById(id);
    }

    public List<Requital> getRequitalsByEmployee(String employeeId) {
        return requitalRepository.findByEmployeeId(employeeId);
    }

    public List<Requital> getRequitalsByEmployeeAndPeriod(String employeeId, String period) {
        return requitalRepository.findByEmployeeIdAndPeriod(employeeId, period);
    }

    public Requital updateRequital(String id, RequitalRequest req) {
        return requitalRepository.findById(id).map(re -> {
            if (req.getReason() != null && !req.getReason().isEmpty()) {
                re.setReason(req.getReason());
            }
            if (req.getAmount() != null) {
                re.setAmount(req.getAmount());
            }
            if (req.getDate() != null) {
                re.setDate(req.getDate());
            }
            if (req.getPeriod() != null) {
                re.setPeriod(req.getPeriod());
            }
            if (req.getType() != null) {
                re.setType(req.getType());
            }
            if (req.getEmployeeId() != null) {
                Employee emp = employeeRepository.findById(req.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));
                re.setEmployee(emp);
            }
            re.setUpdatedAt(new Date());
            Requital saved = requitalRepository.save(re);
            try {
                luceneIndexService.index("requitals", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index requital", e);
            }
            return saved;
        }).orElse(null);
    }

    public void deleteRequital(String id) {
        requitalRepository.deleteById(id);
        try {
            luceneIndexService.delete("requitals", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa requital khỏi index", e);
        }
    }

    @PostConstruct
    public void syncAllRequitalsToIndex() {
        try {
            luceneIndexService.deleteAll("requitals");
            List<Requital> requitals = getAllRequitals();
            luceneIndexService.indexBatch("requitals", requitals);
        } catch (IOException e) {
            logger.error("Lỗi khi đồng bộ lại index requitals", e);
        }
    }
}
