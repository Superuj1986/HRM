package com.hrm.service;

import com.hrm.dto.ContractRequest;
import com.hrm.events.ContractEvent;
import com.hrm.kafka.producer.ContractProducer;
import com.hrm.model.Contract;
import com.hrm.model.Employee;
import com.hrm.repository.ContractRepository;
import com.hrm.repository.EmployeeRepository;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ContractService {
    private final ContractRepository contractRepository;
    private final EmployeeRepository employeeRepository;
    private final LuceneIndexService luceneIndexService;
    private final ContractProducer contractProducer;
    private static final Logger logger = LoggerFactory.getLogger(ContractService.class);

    @Autowired
    public ContractService(ContractRepository contractRepository, LuceneIndexService luceneIndexService, EmployeeRepository employeeRepository, ContractProducer contractProducer) {
        this.contractRepository = contractRepository;
        this.luceneIndexService = luceneIndexService;
        this.employeeRepository = employeeRepository;
        this.contractProducer = contractProducer;
    }

    public Contract createContract(ContractRequest req) {
        Employee emp = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));

        Contract contract = Contract.builder()
                .name(req.getName())
                .contractType(req.getContractType())
                .salary(req.getSalary())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .status(req.getStatus())
                .notes(req.getNotes())
                .employee(emp)
                .build();

        Contract saved = contractRepository.save(contract);
        try {
            luceneIndexService.index("contracts", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm hợp đồng vào index", e);
        }
        ContractEvent event = ContractEvent.builder()
                .Id(saved.getId())
                .Name(saved.getName())
                .employeeName(emp.getName())
                .actorName("Superuj1234")
                .eventType("contract_created")
                .build();
        contractProducer.sendContractEvent(event);
        return saved;
    }

    public List<Contract> getAllContracts() {
        return contractRepository.findAll();
    }

    public Optional<Contract> getContractById(String id) {
        return contractRepository.findById(id);
    }

    public Contract updateContract(String id, ContractRequest req) {
        return contractRepository.findById(id).map(con -> {
            if (req.getName() != null && !req.getName().isEmpty()) con.setName(req.getName());
            if (req.getContractType() != null && !req.getContractType().isEmpty()) con.setContractType(req.getContractType());
            if (req.getSalary() != null) con.setSalary(req.getSalary());
            if (req.getStartDate() != null) con.setStartDate(req.getStartDate());
            if (req.getEndDate() != null) con.setEndDate(req.getEndDate());
            if (req.getStatus() != null && !req.getStatus().isEmpty()) con.setStatus(req.getStatus());
            if (req.getNotes() != null && !req.getNotes().isEmpty()) con.setNotes(req.getNotes());
            Employee emp = employeeRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));
            if (req.getEmployeeId() != null) {
                con.setEmployee(emp);
            }

            Contract saved = contractRepository.save(con);
            try {
                luceneIndexService.index("contracts", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index hợp đồng ", e);
                throw new RuntimeException("Indexing failed", e);
            }
            ContractEvent event = ContractEvent.builder()
                    .Id(saved.getId())
                    .Name(saved.getName())
                    .employeeName(emp.getName())
                    .actorName("Superuj1234")
                    .eventType("contract_updated")
                    .build();
            contractProducer.sendContractEvent(event);
            return saved;
        }).orElse(null);
    }

    public void deleteContract(String id) {
        contractRepository.deleteById(id);
        try {
            luceneIndexService.delete("contracts", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa index hợp đồng ", e);
        }
        ContractEvent event = ContractEvent.builder()
                .Id(id)
                .Name(id)
                .employeeName(id)
                .actorName("Superuj1234")
                .eventType("contract_deleted")
                .build();
        contractProducer.sendContractEvent(event);
    }

    public void deleteContracts(List<String> ids) {
        contractRepository.deleteAllById(ids);
        for (String id : ids) {
            try {
                luceneIndexService.delete("contracts", id);
            } catch (IOException e) {
                logger.error("Lỗi khi xóa index hợp đồng ", e);
            }
        }
    }

    @PostConstruct
    public void syncAllContractsToIndex() {
        try {
            luceneIndexService.deleteAll("contracts");
        } catch (IOException e) {
            logger.error("Lỗi khi xóa toàn bộ index hợp đồng", e);
            return;
        }

        List<Contract> contracts = getAllContracts();
        for (Contract c : contracts) {
            try {
                luceneIndexService.index("contracts", c);
            } catch (IOException e) {
                logger.error("Lỗi khi index hợp đồng ", e);
            }
        }
    }
}