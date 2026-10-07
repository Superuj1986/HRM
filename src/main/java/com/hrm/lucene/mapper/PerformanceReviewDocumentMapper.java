package com.hrm.lucene.mapper;

import com.hrm.lucene.DocumentMapper;
import com.hrm.model.Employee;
import com.hrm.model.PerformanceReview;
import org.apache.lucene.document.*;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component
public class PerformanceReviewDocumentMapper implements DocumentMapper<PerformanceReview> {

    @Override
    public String indexName() {
        return "performanceReviews";
    }

    @Override
    public Document toDocument(PerformanceReview review) {
        Document doc = new Document();

        doc.add(new StringField("id", review.getId(), Field.Store.YES));

        if (review.getEmployee() != null && review.getEmployee().getName() != null) {
            doc.add(new StoredField("employee_display", review.getEmployee().getName()));
            doc.add(new TextField("employee", review.getEmployee().getName(), Field.Store.NO));
        }

        if (review.getDepartmentId() != null) {
            doc.add(new StoredField("department_display", review.getDepartmentId()));
            doc.add(new StringField("departmentId", review.getDepartmentId(), Field.Store.NO));
        }

        if (review.getReviewPeriod() != null) {
            doc.add(new StoredField("reviewPeriod_display", review.getReviewPeriod()));
            doc.add(new TextField("reviewPeriod", review.getReviewPeriod(), Field.Store.NO));
        }

        if (review.getStartDate() != null) {
            doc.add(new StoredField("startDate_display", review.getStartDate().getTime()));
            doc.add(new LongPoint("startDate", review.getStartDate().getTime()));
        }
        if (review.getEndDate() != null) {
            doc.add(new StoredField("endDate_display", review.getEndDate().getTime()));
            doc.add(new LongPoint("endDate", review.getEndDate().getTime()));
        }

        if (review.getStatus() != null) {
            doc.add(new StoredField("status_display", review.getStatus().name()));
            doc.add(new StringField("status", review.getStatus().name(), Field.Store.NO));
        }

        if (review.getOverallScore() != null) {
            doc.add(new StoredField("overallScore_display", review.getOverallScore()));
            doc.add(new DoublePoint("overallScore", review.getOverallScore()));
        }

        return doc;
    }

    @Override
    public PerformanceReview fromDocument(Document doc) {
        PerformanceReview review = new PerformanceReview();
        review.setId(doc.get("id"));

        String empName = doc.get("employee_display");
        if (empName != null) {
            Employee e = new Employee();
            e.setName(empName);
            review.setEmployee(e);
        }

        review.setDepartmentId(doc.get("department_display"));
        review.setReviewPeriod(doc.get("reviewPeriod_display"));

        String startDateStr = doc.get("startDate_display");
        if (startDateStr != null) {
            review.setStartDate(new Date(Long.parseLong(startDateStr)));
        }
        String endDateStr = doc.get("endDate_display");
        if (endDateStr != null) {
            review.setEndDate(new Date(Long.parseLong(endDateStr)));
        }

        String statusStr = doc.get("status_display");
        if (statusStr != null) {
            review.setStatus(PerformanceReview.ReviewStatus.valueOf(statusStr));
        }

        String scoreStr = doc.get("overallScore_display");
        if (scoreStr != null) {
            review.setOverallScore(Double.valueOf(scoreStr));
        }

        return review;
    }

    @Override
    public String[] defaultSearchFields() {
        return new String[]{"employee", "reviewPeriod", "departmentId"};
    }
}