package com.hrm.service;

import com.hrm.dto.PerformanceReviewRequest;
import com.hrm.events.PerformanceReviewEvent;
import com.hrm.kafka.producer.PerformanceReviewProducer;
import com.hrm.model.PerformanceReview;
import com.hrm.repository.PerformanceReviewRepository;
import com.hrm.repository.EmployeeRepository;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PerformanceReviewService {
    private final PerformanceReviewRepository performanceReviewRepository;
    private final EmployeeRepository employeeRepository;
    private final PerformanceReviewProducer performanceReviewProducer;
    private final LuceneIndexService luceneIndexService;

    private static final Logger logger = LoggerFactory.getLogger(PerformanceReviewService.class);

    @Autowired
    public PerformanceReviewService(PerformanceReviewRepository performanceReviewRepository,
                                    EmployeeRepository employeeRepository,
                                    LuceneIndexService luceneIndexService,
                                    PerformanceReviewProducer performanceReviewProducer) {
        this.performanceReviewRepository = performanceReviewRepository;
        this.employeeRepository = employeeRepository;
        this.luceneIndexService = luceneIndexService;
        this.performanceReviewProducer = performanceReviewProducer;
    }

    public PerformanceReview createPerformanceReview(PerformanceReviewRequest req) {
        var emp = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));

        PerformanceReview review = PerformanceReview.builder()
                .employee(emp)
                .departmentId(req.getDepartmentId())
                .reviewPeriod(req.getReviewPeriod())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .status(req.getStatus() != null ? req.getStatus() : PerformanceReview.ReviewStatus.NOT_STARTED)
                .goals(req.getGoals())
                .build();

        review.calculateOverallScore();
        PerformanceReview saved = performanceReviewRepository.save(review);

        try {
            luceneIndexService.index("performanceReviews", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm performance review vào index", e);
        }
        PerformanceReviewEvent event = new PerformanceReviewEvent(
                saved.getId(),
                saved.getEmployee().getId(),
                saved.getDepartmentId(),
                saved.getOverallScore(),
                saved.getReviewPeriod()
        );
        performanceReviewProducer.sendReviewCreated(event);
        return saved;
    }

    public List<PerformanceReview> getAllPerformanceReviews() {
        return performanceReviewRepository.findAll().stream()
                .peek(PerformanceReview::calculateOverallScore)
                .collect(Collectors.toList());
    }

    public Optional<PerformanceReview> getPerformanceReviewById(String id) {
        return performanceReviewRepository.findById(id)
                .map(review -> {
                    review.calculateOverallScore();
                    return review;
                });
    }

    public PerformanceReview updateReview(String id, PerformanceReviewRequest req) {
        return performanceReviewRepository.findById(id).map(existing -> {
            if (req.getEmployeeId() != null) {
                var emp = employeeRepository.findById(req.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + req.getEmployeeId()));
                existing.setEmployee(emp);
            }
            if (req.getDepartmentId() != null) existing.setDepartmentId(req.getDepartmentId());
            if (req.getReviewPeriod() != null) existing.setReviewPeriod(req.getReviewPeriod());
            if (req.getStartDate() != null) existing.setStartDate(req.getStartDate());
            if (req.getEndDate() != null) existing.setEndDate(req.getEndDate());
            if (req.getStatus() != null) existing.setStatus(req.getStatus());
            if (req.getGoals() != null && !req.getGoals().isEmpty()) existing.setGoals(req.getGoals());

            existing.calculateOverallScore();
            PerformanceReview saved = performanceReviewRepository.save(existing);

            try {
                luceneIndexService.index("performanceReviews", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index performance review", e);
            }
            PerformanceReviewEvent event = new PerformanceReviewEvent(
                    saved.getId(),
                    saved.getEmployee().getId(),
                    saved.getDepartmentId(),
                    saved.getOverallScore(),
                    saved.getReviewPeriod()
            );

            performanceReviewProducer.sendReviewUpdated(event);

            return saved;
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy review với ID: " + id));
    }

    public void deleteReview(String id) {
        performanceReviewRepository.deleteById(id);
        try {
            luceneIndexService.delete("performanceReviews", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa performance review khỏi index", e);
        }
    }

    public void bulkDelete(List<String> ids) {
        performanceReviewRepository.deleteByIdIn(ids);
        for (String id : ids) {
            try {
                luceneIndexService.delete("performanceReviews", id);
            } catch (IOException e) {
                logger.error("Lỗi khi xóa performance review trong bulk delete", e);
            }
        }
    }

    @PostConstruct
    public void syncAllPerformanceReviewsToIndex() {
        try {
            luceneIndexService.deleteAll("performanceReviews");
            List<PerformanceReview> reviews = performanceReviewRepository.findAll();
            luceneIndexService.indexBatch("performanceReviews", reviews);
        } catch (IOException e) {
            logger.error("Lỗi khi đồng bộ lại index performance reviews", e);
        }
    }
}