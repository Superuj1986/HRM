package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.PerformanceStats;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;

@Component
public class PerformanceStatsDocumentMapper implements DocumentMapper<PerformanceStats> {
    @Override
    public String indexName() {
        return "performanceStats";
    }

    @Override
    public Document toDocument(PerformanceStats stats) {
        Document doc = new Document();
        doc.add(new StringField("id", stats.getId(), Field.Store.YES));

        if (stats.getEmployeeName() != null) {
            doc.add(new StoredField("employeeName_display", stats.getEmployeeName()));
            doc.add(new TextField("employeeName", stats.getEmployeeName(), Field.Store.NO));
        }
        if (stats.getEmployeeId() != null) {
            doc.add(new StoredField("employeeId_display", stats.getEmployeeId()));
            doc.add(new StringField("employeeId", stats.getEmployeeId(), Field.Store.NO));
        }

        if (stats.getDepartmentName() != null) {
            doc.add(new StoredField("departmentName_display", stats.getDepartmentName()));
            doc.add(new TextField("departmentName", stats.getDepartmentName(), Field.Store.NO));
        }
        if (stats.getDepartmentId() != null) {
            doc.add(new StoredField("departmentId_display", stats.getDepartmentId()));
            doc.add(new StringField("departmentId", stats.getDepartmentId(), Field.Store.NO));
        }

        if (stats.getAverageScore() != null) {
            doc.add(new StoredField("averageScore_display", stats.getAverageScore()));
            doc.add(new DoublePoint("averageScore", stats.getAverageScore()));
        }

        if (stats.getReviewCount() != null) {
            doc.add(new StoredField("reviewCount_display", stats.getReviewCount()));
            doc.add(new LongPoint("reviewCount", stats.getReviewCount()));
        }

        if (stats.getReviewPeriod() != null) {
            doc.add(new StoredField("reviewPeriod_display", stats.getReviewPeriod()));
            doc.add(new TextField("reviewPeriod", stats.getReviewPeriod(), Field.Store.NO));
        }

        if (stats.getScopeType() != null) {
            doc.add(new StoredField("scopeType_display", stats.getScopeType()));
            doc.add(new StringField("scopeType", stats.getScopeType(), Field.Store.NO));
        }

        if (stats.getScopeKey() != null) {
            doc.add(new StoredField("scopeKey_display", stats.getScopeKey()));
            doc.add(new StringField("scopeKey", stats.getScopeKey(), Field.Store.NO));
        }

        return doc;
    }

    @Override
    public PerformanceStats fromDocument(Document doc) {
        PerformanceStats stats = new PerformanceStats();
        stats.setId(doc.get("id"));

        stats.setEmployeeName(doc.get("employeeName_display"));
        stats.setEmployeeId(doc.get("employeeId_display"));

        stats.setDepartmentName(doc.get("departmentName_display"));
        stats.setDepartmentId(doc.get("departmentId_display"));

        String avgScoreStr = doc.get("averageScore_display");
        if (avgScoreStr != null) {
            stats.setAverageScore(Double.valueOf(avgScoreStr));
        }

        String reviewCountStr = doc.get("reviewCount_display");
        if (reviewCountStr != null) {
            stats.setReviewCount(Long.valueOf(reviewCountStr));
        }

        stats.setReviewPeriod(doc.get("reviewPeriod_display"));
        stats.setScopeType(doc.get("scopeType_display"));
        stats.setScopeKey(doc.get("scopeKey_display"));

        return stats;
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"employeeName", "departmentName", "reviewPeriod", "scopeType", "scopeKey"};
    }
}