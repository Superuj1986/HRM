package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Position;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;

@Component
public class PositionDocumentMapper implements DocumentMapper<Position> {
    @Override
    public String indexName() {
        return "positions";
    }

    @Override
    public Document toDocument(Position p) {
        Document doc = new Document();
        doc.add(new StringField("id", p.getId(), Field.Store.YES));

        if (p.getName() != null) {
            doc.add(new StoredField("name_display", p.getName()));
            doc.add(new TextField("name", p.getName(), Field.Store.NO));
        }
        if (p.getDescription() != null) {
            doc.add(new StoredField("description_display", p.getDescription()));
            doc.add(new TextField("description", p.getDescription(), Field.Store.NO));
        }

        return doc;
    }

    @Override
    public Position fromDocument(Document doc) {
        return new Position(
                doc.get("id"),
                doc.get("name_display"),
                doc.get("description_display")
        );
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"name", "description"};
    }
}
