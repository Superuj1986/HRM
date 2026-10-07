package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Employee;
import com.hrm.model.Requital;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component
public class RequitalDocumentMapper implements DocumentMapper<Requital> {

    @Override
    public String indexName() {
        return "requitals";
    }

    @Override
    public Document toDocument(Requital r) {
        Document doc = new Document();
        doc.add(new StringField("id", r.getId(), Field.Store.YES));
        if (r.getEmployee() != null && r.getEmployee().getName() != null) {
            doc.add(new StoredField("employee_display", r.getEmployee().getName()));
            doc.add(new TextField("employee", r.getEmployee().getName(), Field.Store.NO));
        }

        if (r.getReason() != null) {
            doc.add(new StoredField("reason_display", r.getReason()));
            doc.add(new TextField("reason", r.getReason(), Field.Store.NO));
        }

        if (r.getAmount() != null) {
            doc.add(new StoredField("amount_display", r.getAmount()));
            doc.add(new DoublePoint("amount", r.getAmount())); // enables range queries
        }

        if (r.getDate() != null) {
            doc.add(new StoredField("date_display", r.getDate().getTime()));
            doc.add(new LongPoint("date", r.getDate().getTime())); // enables range queries
        }

        if (r.getPeriod() != null) {
            doc.add(new StoredField("period_display", r.getPeriod()));
            doc.add(new TextField("period", r.getPeriod(), Field.Store.NO));
        }

        if (r.getType() != null) {
            doc.add(new StoredField("type_display", r.getType().name()));
            doc.add(new StringField("type", r.getType().name(), Field.Store.NO));
        }

        if (r.getCreatedAt() != null) {
            doc.add(new StoredField("createdAt_display", r.getCreatedAt().getTime()));
            doc.add(new LongPoint("createdAt", r.getCreatedAt().getTime()));
        }
        if (r.getUpdatedAt() != null) {
            doc.add(new StoredField("updatedAt_display", r.getUpdatedAt().getTime()));
            doc.add(new LongPoint("updatedAt", r.getUpdatedAt().getTime()));
        }

        return doc;
    }

    @Override
    public Requital fromDocument(Document doc) {
        Requital r = new Requital();
        r.setId(doc.get("id"));

        String employeeName = doc.get("employee_display");
        if (employeeName != null) {
            Employee e = new Employee();
            e.setName(employeeName);
            r.setEmployee(e);
        }

        r.setReason(doc.get("reason_display"));

        String amountStr = doc.get("amount_display");
        if (amountStr != null) {
            r.setAmount(Double.valueOf(amountStr));
        }

        String dateStr = doc.get("date_display");
        if (dateStr != null) {
            r.setDate(new Date(Long.parseLong(dateStr)));
        }

        r.setPeriod(doc.get("period_display"));

        String typeStr = doc.get("type_display");
        if (typeStr != null) {
            r.setType(Requital.Type.valueOf(typeStr));
        }

        String createdAtStr = doc.get("createdAt_display");
        if (createdAtStr != null) {
            r.setCreatedAt(new Date(Long.parseLong(createdAtStr)));
        }

        String updatedAtStr = doc.get("updatedAt_display");
        if (updatedAtStr != null) {
            r.setUpdatedAt(new Date(Long.parseLong(updatedAtStr)));
        }

        return r;
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"reason", "employee", "period"};
    }
}