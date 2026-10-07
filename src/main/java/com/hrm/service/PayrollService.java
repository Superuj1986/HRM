package com.hrm.service;

import com.hrm.model.*;
import com.hrm.repository.*;
import com.hrm.dto.PayrollRequest;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;



@Service
public class PayrollService {
    private final PayrollRepository payrollRepository;
    private final RequitalRepository requitalRepository;
    private final AllowanceRepository allowanceRepository;
    private final EmployeeRepository employeeRepository;
    private final ContractRepository contractRepository;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(PayrollService.class);

    @Autowired
    public PayrollService(PayrollRepository payrollRepository, RequitalRepository requitalRepository,
                          AllowanceRepository allowanceRepository, EmployeeRepository employeeRepository,
                          ContractRepository contractRepository, LuceneIndexService luceneIndexService) {
        this.payrollRepository = payrollRepository;
        this.requitalRepository = requitalRepository;
        this.allowanceRepository = allowanceRepository;
        this.employeeRepository = employeeRepository;
        this.contractRepository = contractRepository;
        this.luceneIndexService = luceneIndexService;
    }
    private BigDecimal bd(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value);
    }

    private BigDecimal bd(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
    private Date getFirstDayOfPeriod(String period) {
        YearMonth ym = YearMonth.parse(period);
        return Date.from(ym.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    private void calculatePayroll(Payroll payroll) {
        BigDecimal base = bd(payroll.getBaseSalary());

        BigDecimal allowanceTotal = Optional.ofNullable(payroll.getAllowances())
                .orElse(Collections.emptyList())
                .stream()
                .map(a -> bd(a.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal bonusTotal = Optional.ofNullable(payroll.getBonus())
                .orElse(Collections.emptyList())
                .stream()
                .map(b -> bd(b.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal gross = base.add(allowanceTotal).add(bonusTotal);
        payroll.setGrossSalary(gross);

        BigDecimal deductionTotal = Optional.ofNullable(payroll.getDeductions())
                .orElse(Collections.emptyList())
                .stream()
                .map(d -> bd(d.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal net = gross.subtract(deductionTotal);
        payroll.setNetSalary(net);
    }

    public Payroll previewPayrollForEmployee(String employeeId, String period, List<String> allowanceIds) {
        Date checkDate = getFirstDayOfPeriod(period);
        Contract contract = contractRepository.findActiveContractByEmployeeAndDate(employeeId, checkDate)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Không tìm thấy hợp đồng hiệu lực cho nhân viên " + employeeId )
                );
        BigDecimal baseSalary = bd(contract.getSalary());

        List<Requital> requitals = requitalRepository.findByEmployeeIdAndPeriod(employeeId, period);
        List<Requital> bonuses = requitals.stream()
                .filter(r -> r.getType() == Requital.Type.REWARD)
                .collect(Collectors.toList());
        List<Requital> deductions = requitals.stream()
                .filter(r -> r.getType() == Requital.Type.DISCIPLINE)
                .collect(Collectors.toList());

        List<Allowance> selectedAllowances = allowanceIds == null || allowanceIds.isEmpty()
                ? Collections.emptyList() : allowanceRepository.findAllById(allowanceIds);
        List<Payroll.Allowance> payrollAllowances = selectedAllowances.stream()
                .map(a -> new Payroll.Allowance(a.getId(), a.getName(), bd(a.getAmount()))) .collect(Collectors.toList());

        Payroll payroll = new Payroll();
        payroll.setEmployee(contract.getEmployee());
        payroll.setPeriod(period); payroll.setBaseSalary(baseSalary);
        payroll.setBonus(bonuses); payroll.setDeductions(deductions);
        payroll.setAllowances(payrollAllowances);
        payroll.setCreatedAt(new Date());
        payroll.setUpdatedAt(new Date());
        calculatePayroll(payroll);
        return payroll;
    }
    public Payroll savePayroll(Payroll payroll) {
        boolean exists = payrollRepository.existsByEmployeeAndPeriod(payroll.getEmployee(), payroll.getPeriod());
        if (exists) {
            throw new RuntimeException("Đã tồn tại bảng lương cho nhân viên này trong kỳ " + payroll.getPeriod());
        }

        payroll.setCreatedAt(new Date());
        payroll.setUpdatedAt(new Date());
        calculatePayroll(payroll);

        Payroll saved = payrollRepository.save(payroll);

        try {
            luceneIndexService.index("payrolls", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm payroll vào index", e);
        }
        return saved;
    }

    public List<Payroll> getAllPayrolls() {
        return payrollRepository.findAll();
    }

    public Optional<Payroll> getPayrollById(String id) {
        return payrollRepository.findById(id);
    }

    public Payroll updatePayroll(String id, PayrollRequest req) {
        return payrollRepository.findById(id).map(existing -> {
            if (req.getEmployeeId() != null) {
                Employee emp = employeeRepository.findById(req.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));
                existing.setEmployee(emp);
            }

            if (req.getBaseSalary() != null) {
                existing.setBaseSalary(req.getBaseSalary());
            }

            if (req.getAllowanceIds() != null) {
                List<Allowance> selectedAllowances = allowanceRepository.findAllById(req.getAllowanceIds());
                existing.setAllowances(
                        selectedAllowances.stream()
                                .map(a -> new Payroll.Allowance(a.getId(), a.getName(), a.getAmount()))
                                .toList()
                );
            }

            if (req.getBonusIds() != null) {
                existing.setBonus(requitalRepository.findAllById(req.getBonusIds()));
            }

            if (req.getDeductionIds() != null) {
                existing.setDeductions(requitalRepository.findAllById(req.getDeductionIds()));
            }

            if (req.getPeriod() != null) {
                existing.setPeriod(req.getPeriod());
            }

            if (req.getPaidAt() != null) {
                existing.setPaidAt(req.getPaidAt());
            }
            existing.setUpdatedAt(new Date());
            calculatePayroll(existing);
            Payroll saved = payrollRepository.save(existing);

            try {
                luceneIndexService.index("payrolls", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index payroll", e);
            }

            return saved;
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy bảng lương với ID: " + id));
    }

    public void deletePayroll(String id) {
        payrollRepository.deleteById(id);
        try {
            luceneIndexService.delete("payrolls", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa payroll khỏi index", e);
        }
    }
    public List<Payroll> getPayrollsByPeriod(String period) {
        return payrollRepository.findByPeriod(period);
    }

    public BigDecimal payAllForPeriod(String period) {
        List<Payroll> payrolls = payrollRepository.findByPeriod(period);
        if (payrolls.isEmpty()) {
            throw new RuntimeException("Không có bảng lương nào trong kỳ " + period);
        }

        BigDecimal totalPaid = BigDecimal.ZERO;
        Date now = new Date();

        for (Payroll pr : payrolls) {
            if (pr.getPaidAt() == null) {
                pr.setPaidAt(now);
                pr.setUpdatedAt(now);
                payrollRepository.save(pr);
            }
            totalPaid = totalPaid.add(pr.getNetSalary() != null ? pr.getNetSalary() : BigDecimal.ZERO);
        }

        return totalPaid;
    }
    @PostConstruct
    public void syncAllPayrollsToIndex() {
        try {
            luceneIndexService.deleteAll("payrolls");
            List<Payroll> payrolls = payrollRepository.findAll();
            luceneIndexService.indexBatch("payrolls", payrolls);
            logger.info("Đồng bộ {} payrolls vào Lucene index thành công", payrolls.size());
        } catch (IOException e) {
            logger.error("Lỗi khi đồng bộ lại index payrolls", e);
        }
    }
}

