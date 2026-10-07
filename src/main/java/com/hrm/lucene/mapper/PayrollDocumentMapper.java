package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Employee;
import com.hrm.model.Payroll;
import com.hrm.model.Requital;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class PayrollDocumentMapper implements DocumentMapper<Payroll> {

    @Override
    public String indexName() {
        return "payrolls";
    }

    @Override
    public Document toDocument(Payroll p) {
        Document doc = new Document();

        doc.add(new StringField("id", p.getId(), Field.Store.YES));

        if (p.getEmployee() != null && p.getEmployee().getName() != null) {
            doc.add(new StoredField("employee_display", p.getEmployee().getName()));
            doc.add(new TextField("employee", p.getEmployee().getName(), Field.Store.NO));
        }

        if (p.getBaseSalary() != null) {
            doc.add(new StoredField("baseSalary_display", p.getBaseSalary().toPlainString()));
            doc.add(new DoublePoint("baseSalary", p.getBaseSalary().doubleValue()));
        }

        if (p.getAllowances() != null) {
            for (Payroll.Allowance a : p.getAllowances()) {
                if (a.getName() != null) {
                    doc.add(new StoredField("allowance_display", a.getName() + ":" + a.getAmount()));
                    doc.add(new TextField("allowance", a.getName(), Field.Store.NO));
                }
            }
        }

        if (p.getBonus() != null) {
            for (Requital r : p.getBonus()) {
                if (r.getReason() != null) {
                    doc.add(new StoredField("bonus_display", r.getReason() + ":" + r.getAmount()));
                    doc.add(new TextField("bonus", r.getReason(), Field.Store.NO));
                }
            }
        }

        if (p.getDeductions() != null) {
            for (Requital r : p.getDeductions()) {
                if (r.getReason() != null) {
                    doc.add(new StoredField("deduction_display", r.getReason() + ":" + r.getAmount()));
                    doc.add(new TextField("deduction", r.getReason(), Field.Store.NO));
                }
            }
        }

        if (p.getGrossSalary() != null) {
            doc.add(new StoredField("grossSalary_display", p.getGrossSalary().toPlainString()));
            doc.add(new DoublePoint("grossSalary", p.getGrossSalary().doubleValue()));
        }

        if (p.getNetSalary() != null) {
            doc.add(new StoredField("netSalary_display", p.getNetSalary().toPlainString()));
            doc.add(new DoublePoint("netSalary", p.getNetSalary().doubleValue()));
        }

        if (p.getPaidAt() != null) {
            doc.add(new StoredField("paidAt_display", p.getPaidAt().getTime()));
            doc.add(new LongPoint("paidAt", p.getPaidAt().getTime()));
        }

        if (p.getPeriod() != null) {
            doc.add(new StoredField("period_display", p.getPeriod()));
            doc.add(new TextField("period", p.getPeriod(), Field.Store.NO));
        }

        if (p.getCreatedAt() != null) {
            doc.add(new StoredField("createdAt_display", p.getCreatedAt().getTime()));
            doc.add(new LongPoint("createdAt", p.getCreatedAt().getTime()));
        }
        if (p.getUpdatedAt() != null) {
            doc.add(new StoredField("updatedAt_display", p.getUpdatedAt().getTime()));
            doc.add(new LongPoint("updatedAt", p.getUpdatedAt().getTime()));
        }

        return doc;
    }

    @Override
    public Payroll fromDocument(Document doc) {
        Payroll p = new Payroll();
        p.setId(doc.get("id"));

        String empName = doc.get("employee_display");
        if (empName != null) {
            Employee e = new Employee();
            e.setName(empName);
            p.setEmployee(e);
        }

        String baseSalaryStr = doc.get("baseSalary_display");
        if (baseSalaryStr != null) {
            p.setBaseSalary(new BigDecimal(baseSalaryStr));
        }

        String grossSalaryStr = doc.get("grossSalary_display");
        if (grossSalaryStr != null) {
            p.setGrossSalary(new BigDecimal(grossSalaryStr));
        }

        String netSalaryStr = doc.get("netSalary_display");
        if (netSalaryStr != null) {
            p.setNetSalary(new BigDecimal(netSalaryStr));
        }

        String paidAtStr = doc.get("paidAt_display");
        if (paidAtStr != null) {
            p.setPaidAt(new Date(Long.parseLong(paidAtStr)));
        }

        p.setPeriod(doc.get("period_display"));

        String createdAtStr = doc.get("createdAt_display");
        if (createdAtStr != null) {
            p.setCreatedAt(new Date(Long.parseLong(createdAtStr)));
        }

        String updatedAtStr = doc.get("updatedAt_display");
        if (updatedAtStr != null) {
            p.setUpdatedAt(new Date(Long.parseLong(updatedAtStr)));
        }

        List<String> allowanceDisplays = Arrays.asList(doc.getValues("allowance_display"));
        List<Payroll.Allowance> allowances = new ArrayList<>();
        for (String a : allowanceDisplays) {
            String[] parts = a.split(":");
            if (parts.length == 2) {
                allowances.add(Payroll.Allowance.builder()
                        .name(parts[0])
                        .amount(new BigDecimal(parts[1]))
                        .build());
            }
        }
        p.setAllowances(allowances);

        List<String> bonusDisplays = Arrays.asList(doc.getValues("bonus_display"));
        List<Requital> bonuses = new ArrayList<>();
        for (String b : bonusDisplays) {
            String[] parts = b.split(":");
            if (parts.length == 2) {
                Requital r = new Requital();
                r.setReason(parts[0]);
                r.setAmount(Double.valueOf(parts[1]));
                bonuses.add(r);
            }
        }
        p.setBonus(bonuses);

        List<String> deductionDisplays = Arrays.asList(doc.getValues("deduction_display"));
        List<Requital> deductions = new ArrayList<>();
        for (String d : deductionDisplays) {
            String[] parts = d.split(":");
            if (parts.length == 2) {
                Requital r = new Requital();
                r.setReason(parts[0]);
                r.setAmount(Double.valueOf(parts[1]));
                deductions.add(r);
            }
        }
        p.setDeductions(deductions);

        return p;
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"employee", "period", "allowance", "bonus", "deduction"};
    }
}