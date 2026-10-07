package com.hrm.controller;

import com.hrm.dto.PayrollRequest;
import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.Payroll;
import com.hrm.service.PayrollService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payrolls")
public class PayrollController {

    private final PayrollService payrollService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(PayrollController.class);

    @Autowired
    public PayrollController(PayrollService payrollService, LuceneIndexService luceneIndexService) {
        this.payrollService = payrollService;
        this.luceneIndexService = luceneIndexService;
    }

    @GetMapping
    public ResponseEntity<List<Payroll>> getAllPayrolls() {
        return ResponseEntity.ok(payrollService.getAllPayrolls());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payroll> getPayrollById(@PathVariable String id) {
        return payrollService.getPayrollById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payroll> updatePayroll(@PathVariable String id,
                                                 @RequestBody PayrollRequest req) {
        Payroll updated = payrollService.updatePayroll(id, req);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayroll(@PathVariable String id) {
        payrollService.deletePayroll(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/preview")
    public ResponseEntity<Payroll> previewPayroll(
            @RequestParam String employeeId,
            @RequestParam String period,
            @RequestBody(required = false) List<String> allowanceIds
    ) {
        Payroll preview = payrollService.previewPayrollForEmployee(employeeId, period, allowanceIds);
        return ResponseEntity.ok(preview);
    }

    @PostMapping("/save")
    public ResponseEntity<Payroll> savePayroll(@RequestBody Payroll payroll) {
        Payroll saved = payrollService.savePayroll(payroll);
        return ResponseEntity.ok(saved);
    }
    @GetMapping("/preview-all")
    public ResponseEntity<List<Payroll>> previewPayrollsByPeriod(@RequestParam String period) {
        List<Payroll> payrolls = payrollService.getPayrollsByPeriod(period);
        return ResponseEntity.ok(payrolls);
    }

    @PostMapping("/pay-period")
    public ResponseEntity<BigDecimal> payPeriod(@RequestParam String period) {
        BigDecimal total = payrollService.payAllForPeriod(period);
        return ResponseEntity.ok(total);
    }
    @GetMapping("/search")
    public ResponseEntity<List<Payroll>> searchPayroll(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit
    ){
        try{
            List<Payroll> results = luceneIndexService.search("payrolls",q,null,limit);
            logger.info("Tìm kiếm nhân viên với từ khóa '{}', kết quả : {}", q, results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e){
            logger.error("Lỗi khi tìm kiếm nhân viên với từ khóa: {}",q,e);
            return ResponseEntity.internalServerError().build();
        }
    }
}