package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Employee;
import com.hrm.model.TaskAssignment;
import com.hrm.model.TaskMaster;
import com.hrm.repository.EmployeeRepository;
import com.hrm.repository.TaskMasterRepository;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Component
public class TaskAssignmentMapper implements DocumentMapper<TaskAssignment> {

    private final EmployeeRepository employeeRepository;
    private final TaskMasterRepository taskMasterRepository;

    public TaskAssignmentMapper(EmployeeRepository employeeRepository, TaskMasterRepository taskMasterRepository) {
        this.employeeRepository = employeeRepository;
        this.taskMasterRepository = taskMasterRepository;
    }

    @Override
    public String indexName() {
        return "task_assignment";
    }

    @Override
    public Document toDocument(TaskAssignment task) {
        Document doc = new Document();

        // ID
        doc.add(new StringField("id", task.getId(), Field.Store.YES));

        // KPI ID
        if (task.getKpiId() != null) {
            doc.add(new StoredField("kpiId_display", task.getKpiId()));
            doc.add(new StringField("kpiId", task.getKpiId(), Field.Store.NO));

            Optional<TaskMaster> taskMaster = taskMasterRepository.findById(task.getKpiId());
            if (taskMaster.isPresent() && taskMaster.get().getName() != null) {
                String taskMasterName = taskMaster.get().getName();
                doc.add(new StoredField("taskMasterName_display",taskMasterName));
                doc.add(new TextField("taskMasterName",taskMasterName,Field.Store.NO));
            }
        }

        // Employee ID
        if (task.getEmployeeId() != null) {
            doc.add(new StoredField("employeeId_display", task.getEmployeeId()));
            doc.add(new StringField("employeeId", task.getEmployeeId(), Field.Store.NO));

            Optional<Employee> employee = employeeRepository.findById(task.getEmployeeId());
            if (employee.isPresent() && employee.get().getName() != null) {
                String employeeName = employee.get().getName();
                doc.add(new StoredField("employeeName_display", employeeName));
                doc.add(new TextField("employeeName", employeeName, Field.Store.NO)); }
        }

        // Period
        if (task.getPeriod() != null) {
            doc.add(new StoredField("period_display", task.getPeriod()));
            doc.add(new TextField("period", task.getPeriod(), Field.Store.NO));
        }

        // Target Value
        if (task.getTargetValue() != null) {
            doc.add(new StoredField("targetValue_display", task.getTargetValue()));
            doc.add(new DoublePoint("targetValue", task.getTargetValue()));
        }

        // Weight
        if (task.getWeight() != null) {
            doc.add(new StoredField("weight_display", task.getWeight()));
            doc.add(new DoublePoint("weight", task.getWeight()));
        }

        // Status
        if (task.getStatus() != null) {
            doc.add(new StoredField("status_display", task.getStatus()));
            doc.add(new StringField("status", task.getStatus(), Field.Store.NO));
        }

        // AssignedAt
        if (task.getAssignedAt() != null) {
            long assignedMillis = task.getAssignedAt().toInstant(ZoneOffset.UTC).toEpochMilli();
            doc.add(new StoredField("assignedAt_display", assignedMillis));
            doc.add(new LongPoint("assignedAt", assignedMillis));
        }

        // Actual Value
        if (task.getActualValue() != null) {
            doc.add(new StoredField("actualValue_display", task.getActualValue()));
            doc.add(new DoublePoint("actualValue", task.getActualValue()));
        }

        // RecordedAt
        if (task.getRecordedAt() != null) {
            long recordedMillis = task.getRecordedAt().toInstant(ZoneOffset.UTC).toEpochMilli();
            doc.add(new StoredField("recordedAt_display", recordedMillis));
            doc.add(new LongPoint("recordedAt", recordedMillis));
        }

        return doc;
    }

    @Override
    public TaskAssignment fromDocument(Document doc) {
        TaskAssignment task = new TaskAssignment();
        task.setId(doc.get("id"));

        task.setKpiId(doc.get("kpiId_display"));
        task.setEmployeeId(doc.get("employeeId_display"));
        task.setPeriod(doc.get("period_display"));
        task.setStatus(doc.get("status_display"));

        String targetStr = doc.get("targetValue_display");
        if (targetStr != null) {
            task.setTargetValue(Double.valueOf(targetStr));
        }

        String weightStr = doc.get("weight_display");
        if (weightStr != null) {
            task.setWeight(Double.valueOf(weightStr));
        }

        String actualStr = doc.get("actualValue_display");
        if (actualStr != null) {
            task.setActualValue(Double.valueOf(actualStr));
        }

        String assignedStr = doc.get("assignedAt_display");
        if (assignedStr != null) {
            long assignedMillis = Long.parseLong(assignedStr);
            task.setAssignedAt(LocalDateTime.ofEpochSecond(assignedMillis / 1000, 0, ZoneOffset.UTC));
        }

        String recordedStr = doc.get("recordedAt_display");
        if (recordedStr != null) {
            long recordedMillis = Long.parseLong(recordedStr);
            task.setRecordedAt(LocalDateTime.ofEpochSecond(recordedMillis / 1000, 0, ZoneOffset.UTC));
        }
        String taskName = doc.get("taskMasterName_display");
        String employeeName = doc.get("employeeName_display");

        return task;
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"taskMasterName","employeeId", "employeeName", "kpiId", "period", "status"};
    }
}