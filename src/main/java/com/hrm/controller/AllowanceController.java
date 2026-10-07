package com.hrm.controller;

import com.hrm.model.Allowance;
import com.hrm.service.AllowanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/allowances")
public class AllowanceController {
    private final AllowanceService allowanceService;

    @Autowired
    public AllowanceController(AllowanceService allowanceService) {
        this.allowanceService = allowanceService;
    }

    @PostMapping
    public ResponseEntity<Allowance> createAllowance(@RequestBody Allowance allowance) {
        return ResponseEntity.ok(allowanceService.createAllowance(allowance));
    }

    @GetMapping
    public ResponseEntity<List<Allowance>> getAllAllowances() {
        return ResponseEntity.ok(allowanceService.getAllAllowances());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Allowance> getAllowanceById(@PathVariable String id) {
        return allowanceService.getAllowanceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Allowance> updateAllowance(@PathVariable String id, @RequestBody Allowance allowance) {
        return ResponseEntity.ok(allowanceService.updateAllowance(id, allowance));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAllowance(@PathVariable String id) {
        allowanceService.deleteAllowance(id);
        return ResponseEntity.noContent().build();
    }
}