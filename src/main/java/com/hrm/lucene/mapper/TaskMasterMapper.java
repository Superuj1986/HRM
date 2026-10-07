package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.TaskMaster;
import org.springframework.stereotype.Component;
import org.apache.lucene.document.*;
import org.apache.lucene.index.IndexableField;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class TaskMasterMapper implements DocumentMapper<TaskMaster> {
    @Override
    public String indexName() { return "task_master"; }
    @Override public Document toDocument(TaskMaster task) {
        Document doc = new Document();
        doc.add(new StringField("id", task.getId(), Field.Store.YES));
        if (task.getName() != null) {
            doc.add(new StoredField("name_display", task.getName()));
            doc.add(new TextField("name", task.getName(), Field.Store.NO));
        }
        if (task.getDescription() != null) {
            doc.add(new StoredField("description_display", task.getDescription()));
            doc.add(new TextField("description", task.getDescription(), Field.Store.NO));
        }
        if (task.getType() != null) {
            doc.add(new StoredField("type_display", task.getType()));
            doc.add(new StringField("type", task.getType(), Field.Store.NO));
        }
        if (task.getScoringType() != null) {
            doc.add(new StoredField("scoringType_display", task.getScoringType()));
            doc.add(new StringField("scoringType", task.getScoringType(), Field.Store.NO));
        }
        if (task.getUnit() != null) {
            doc.add(new StoredField("unit_display", task.getUnit()));
            doc.add(new StringField("unit", task.getUnit(), Field.Store.NO));
        }
        if (task.getStatus() != null) {
            doc.add(new StoredField("status_display", task.getStatus()));
            doc.add(new StringField("status", task.getStatus(), Field.Store.NO));
        }
        if (task.getCreatedAt() != null) {
            long createdMillis = task.getCreatedAt().toInstant(ZoneOffset.UTC).toEpochMilli();
            doc.add(new StoredField("createdAt_display", createdMillis));
            doc.add(new LongPoint("createdAt", createdMillis));
        }
        if (task.getUpdatedAt() != null) {
            long updatedMillis = task.getUpdatedAt().toInstant(ZoneOffset.UTC).toEpochMilli();
            doc.add(new StoredField("updatedAt_display", updatedMillis));
            doc.add(new LongPoint("updatedAt", updatedMillis));
        }
        return doc;
    }
    @Override
    public TaskMaster fromDocument(Document doc) {
        TaskMaster task = new TaskMaster();
        task.setId(doc.get("id"));
        task.setName(doc.get("name_display"));
        task.setDescription(doc.get("description_display"));
        task.setType(doc.get("type_display"));
        task.setScoringType(doc.get("scoringType_display"));
        task.setUnit(doc.get("unit_display"));
        task.setStatus(doc.get("status_display"));
        String createdStr = doc.get("createdAt_display");
        if (createdStr != null) {
            long createdMillis = Long.parseLong(createdStr);
            task.setCreatedAt(LocalDateTime.ofEpochSecond(createdMillis / 1000, 0, ZoneOffset.UTC));
        }
        String updatedStr = doc.get("updatedAt_display");
        if (updatedStr != null) {
            long updatedMillis = Long.parseLong(updatedStr);
            task.setUpdatedAt(LocalDateTime.ofEpochSecond(updatedMillis / 1000, 0, ZoneOffset.UTC));
        } return task;
    }
    @Override
    public String[] defaultSearchFields() {
        return new String[]{"name", "description", "type", "scoringType", "unit", "status"};
    }
}