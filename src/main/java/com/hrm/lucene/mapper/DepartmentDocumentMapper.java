package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Department;
import com.hrm.model.Position;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class DepartmentDocumentMapper implements DocumentMapper<Department> {
    @Override
    public String indexName() {
        return "departments";
    }

    @Override
    public Document toDocument(Department d) {
        Document doc = new Document();
        doc.add(new StringField("id", d.getId(), Field.Store.YES));

        if (d.getName() != null) {
            doc.add(new StoredField("name_display", d.getName()));
            doc.add(new TextField("name", d.getName(), Field.Store.NO));
        }
        if (d.getDescription() != null) {
            doc.add(new StoredField("description_display", d.getDescription()));
            doc.add(new TextField("description", d.getDescription(), Field.Store.NO));
        }
        if (d.getManagerId() != null) {
            doc.add(new StringField("manager_id", d.getManagerId(), Field.Store.YES));
        }
        if (d.getPositions() != null && !d.getPositions().isEmpty()) {
            for (Position pos : d.getPositions()) {
                if (pos != null) {
                    if (pos.getId() != null) {
                        doc.add(new StringField("position_id", pos.getId(), Field.Store.YES));
                    }
                    if (pos.getName() != null) {
                        doc.add(new StoredField("position_name", pos.getName()));
                        doc.add(new TextField("position", pos.getName(), Field.Store.NO));
                    }
                }
            }
        }
        return doc;
    }

    @Override
    public Department fromDocument(Document doc) {
        String[] posNames = doc.getValues("position_name");
        String[] posIds = doc.getValues("position_id");
        List<Position> positions = new ArrayList<>();
        int len = Math.max(posNames.length, posIds.length);
        for (int i = 0; i < len; i++) {
            Position p = new Position();
            if (i < posIds.length) p.setId(posIds[i]);
            if (i < posNames.length) p.setName(posNames[i]);
            positions.add(p);
        }

        return new Department(
                doc.get("id"),
                doc.get("name_display"),
                doc.get("description_display"),
                doc.get("manager_id"),
                positions
        );
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"name", "description", "position"};
    }
}