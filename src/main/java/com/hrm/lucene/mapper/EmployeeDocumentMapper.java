package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Employee;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class EmployeeDocumentMapper implements DocumentMapper<Employee> {

    @Override
    public String indexName() {
        return "employees";
    }

    @Override
    public Document toDocument(Employee e) {
        Document doc = new Document();
        doc.add(new StringField("id", e.getId(), Field.Store.YES));

        if (e.getName() != null) {
            doc.add(new StoredField("name_display", e.getName()));
            doc.add(new TextField("name", e.getName(), Field.Store.NO));
        }
        if (e.getEmail() != null) {
            doc.add(new StoredField("email_display", e.getEmail()));
            doc.add(new TextField("email", e.getEmail(), Field.Store.NO));
        }
        if (e.getPhone() != null) {
            doc.add(new StoredField("phone_display", e.getPhone()));
            doc.add(new TextField("phone", e.getPhone(), Field.Store.NO));
        }
        if (e.getAddress() != null) {
            doc.add(new StoredField("address_display", e.getAddress()));
            doc.add(new TextField("address", e.getAddress(), Field.Store.NO));
        }
        if (e.getGender() != null)
            doc.add(new StringField("gender", e.getGender(), Field.Store.YES));
        if (e.getStatus() != null)
            doc.add(new StringField("status", e.getStatus(), Field.Store.YES));

        if (e.getDepartmentId() != null)
            doc.add(new StringField("departmentId", e.getDepartmentId(), Field.Store.YES));
        if (e.getDepartmentName() != null)
            doc.add(new StoredField("departmentName", e.getDepartmentName()));

        if (e.getPositionId() != null)
            doc.add(new StringField("positionId", e.getPositionId(), Field.Store.YES));
        if (e.getPositionName() != null)
            doc.add(new StoredField("positionName", e.getPositionName()));

        if (e.getDob() != null) {
            long dobMillis = e.getDob()
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            doc.add(new LongPoint("dob", dobMillis));
            doc.add(new StoredField("dob", dobMillis));
        }

        return doc;
    }

    @Override
    public Employee fromDocument(Document doc) {
        LocalDate dob = null;
        String dobStr = doc.get("dob");
        if (dobStr != null) {
            try {
                long millis = Long.parseLong(dobStr);
                dob = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
            } catch (NumberFormatException ignored) {}
        }

        return new Employee(
                doc.get("id"),
                doc.get("name_display"),
                dob,
                doc.get("gender"),
                doc.get("email_display"),
                doc.get("phone_display"),
                doc.get("address_display"),
                doc.get("status"),
                doc.get("departmentId"),
                doc.get("departmentName"),
                doc.get("positionId"),
                doc.get("positionName")
        );
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"name", "email", "phone", "address", "departmentName", "positionName"};
    }
}