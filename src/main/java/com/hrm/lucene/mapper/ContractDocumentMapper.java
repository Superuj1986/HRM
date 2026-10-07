package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Contract;
import com.hrm.model.Employee;
import org.apache.lucene.document.*;
import org.apache.lucene.index.IndexableField;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Component
public class ContractDocumentMapper implements DocumentMapper<Contract> {
    @Override
    public String indexName() {
        return "contracts";
    }

    @Override
    public Document toDocument(Contract c) {
        Document doc = new Document();
        doc.add(new StringField("id", c.getId(), Field.Store.YES));

        if (c.getName() != null) {
            doc.add(new StoredField("name_display", c.getName()));
            doc.add(new TextField("name", c.getName(), Field.Store.NO));
        }
        if (c.getEmployee() != null && c.getEmployee().getName() != null) {
            doc.add(new StoredField("employee_display", c.getEmployee().getName()));
            doc.add(new TextField("employee", c.getEmployee().getName(), Field.Store.NO));
        }
        if (c.getContractType() != null) {
            doc.add(new StoredField("contractType_display", c.getContractType()));
            doc.add(new TextField("contractType", c.getContractType(), Field.Store.NO));
        }
        if (c.getSalary() != null) {
            doc.add(new DoublePoint("salary", c.getSalary().doubleValue()));
            doc.add(new StoredField("salary", c.getSalary().doubleValue()));
        }
        if (c.getStartDate() != null) {
            long startMillis = Date.from(c.getStartDate()
                    .atStartOfDay(ZoneId.systemDefault()).toInstant()).getTime();
            doc.add(new LongPoint("startDate", startMillis));
            doc.add(new StoredField("startDate", startMillis));
        }
        if (c.getEndDate() != null) {
            long endMillis = Date.from(c.getEndDate()
                    .atStartOfDay(ZoneId.systemDefault()).toInstant()).getTime();
            doc.add(new LongPoint("endDate", endMillis));
            doc.add(new StoredField("endDate", endMillis));
        }
        if (c.getStatus() != null) {
            doc.add(new StringField("status", c.getStatus(), Field.Store.YES));
        }
        if (c.getNotes() != null) {
            doc.add(new StoredField("notes_display", c.getNotes()));
            doc.add(new TextField("notes", c.getNotes(), Field.Store.NO));
        }

        return doc;
    }

    @Override
    public Contract fromDocument(Document doc) {

        BigDecimal salary = null;
        IndexableField salaryField = doc.getField("salary");
        if (salaryField != null && salaryField.numericValue() != null) {
            salary = BigDecimal.valueOf(salaryField.numericValue().doubleValue());
        }

        LocalDate startDate = null;
        IndexableField startField = doc.getField("startDate");
        if (startField != null && startField.numericValue() != null) {
            long millis = startField.numericValue().longValue();
            startDate = new Date(millis).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
        }

        LocalDate endDate = null;
        IndexableField endField = doc.getField("endDate");
        if (endField != null && endField.numericValue() != null) {
            long millis = endField.numericValue().longValue();
            endDate = new Date(millis).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
        }

        Employee employee = null;
        String employeeName = doc.get("employee_display");
        if (employeeName != null) {
            employee = new Employee();
            employee.setName(employeeName);
        }

        return new Contract(
                doc.get("id"),
                doc.get("name_display"),
                doc.get("contractType_display"),
                salary,
                startDate,
                endDate,
                doc.get("status"),
                doc.get("notes_display"),
                employee
        );

    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"name", "contractType", "notes", "employee"};
    }
}