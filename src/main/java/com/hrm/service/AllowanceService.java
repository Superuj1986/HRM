package com.hrm.service;

import com.hrm.model.Allowance;
import com.hrm.repository.AllowanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;



@Service
public class AllowanceService {
    private final AllowanceRepository allowanceRepository;

    @Autowired
    public AllowanceService(AllowanceRepository allowanceRepository) {
        this.allowanceRepository = allowanceRepository;
    }

    public Allowance createAllowance(Allowance allowance) {
        allowance.setCreatedAt(new Date());
        allowance.setUpdatedAt(new Date());
        return allowanceRepository.save(allowance);
    }

    public List<Allowance> getAllAllowances() {
        return allowanceRepository.findAll();
    }

    public Optional<Allowance> getAllowanceById(String id) {
        return allowanceRepository.findById(id);
    }

    public Allowance updateAllowance(String id, Allowance updated) {
        return allowanceRepository.findById(id).map(a -> {
            if (updated.getName() != null) a.setName(updated.getName());
            if (updated.getAmount() != null) a.setAmount(updated.getAmount());
            if (updated.getEffectiveFrom() != null) a.setEffectiveFrom(updated.getEffectiveFrom());
            if (updated.getEffectiveTo() != null) a.setEffectiveTo(updated.getEffectiveTo());
            a.setUpdatedAt(new Date());
            return allowanceRepository.save(a);
        }).orElseThrow(() -> new RuntimeException("Allowance not found: " + id));
    }

    public void deleteAllowance(String id) {
        allowanceRepository.deleteById(id);
    }
}