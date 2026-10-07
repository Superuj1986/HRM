package com.hrm.controller;

import com.hrm.dto.ContractRequest;
import com.hrm.model.Contract;
import com.hrm.service.ContractService;
import com.hrm.lucene.LuceneIndexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {
    private final ContractService contractService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(ContractController.class);

    @Autowired
    public ContractController(ContractService contractService, LuceneIndexService luceneIndexService) {
        this.contractService = contractService;
        this.luceneIndexService = luceneIndexService;
    }

    @GetMapping
    public ResponseEntity<List<Contract>> getAllContracts() {
        List<Contract> contracts = contractService.getAllContracts();
        logger.info("Lấy danh sách toàn bộ hợp đồng, tổng số: {}", contracts.size());
        return ResponseEntity.ok(contracts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contract> getContractById(@PathVariable String id) {
        return contractService.getContractById(id)
                .map(contract -> {
                    logger.info("Lấy hợp đồng theo ID: {}", id);
                    return ResponseEntity.ok(contract);
                })
                .orElseGet(() -> {
                    logger.warn("Không tìm thấy hợp đồng với ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<Contract> createContract(@RequestBody ContractRequest req) {
        Contract saved = contractService.createContract(req);
        logger.info("Tạo hợp đồng mới với ID: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contract> updateContract(@PathVariable String id,
                                                   @RequestBody ContractRequest req) {
        Contract updated = contractService.updateContract(id, req);
        if (updated != null) {
            logger.info("Cập nhật hợp đồng với ID: {}", id);
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("Không tìm thấy hợp đồng để cập nhật. ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContract(@PathVariable String id) {
        contractService.deleteContract(id);
        logger.info("Xóa hợp đồng với ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> deleteContracts(@RequestBody List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            logger.warn("Yêu cầu xóa hợp đồng nhưng danh sách ID rỗng");
            return ResponseEntity.badRequest().build();
        }
        contractService.deleteContracts(ids);
        logger.info("Xóa hàng loạt hợp đồng, số lượng: {}", ids.size());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Contract>> searchContracts(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Contract> results = luceneIndexService.search("contracts", q, null, limit);
            logger.info("Tìm kiếm hợp đồng với từ khóa '{}', kết quả: {}", q, results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Lỗi khi tìm kiếm hợp đồng với từ khóa: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}