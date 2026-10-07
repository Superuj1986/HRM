package com.hrm.controller;

import com.hrm.dto.PerformanceReviewRequest;
import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.PerformanceReview;
import com.hrm.service.PerformanceReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/performance-reviews")
public class PerformanceReviewController {

    private final PerformanceReviewService performanceReviewService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(PerformanceReviewController.class);

    @Autowired
    public PerformanceReviewController(PerformanceReviewService performanceReviewService, LuceneIndexService luceneIndexService) {
        this.performanceReviewService = performanceReviewService;
        this.luceneIndexService = luceneIndexService;
    }

    @GetMapping
    public ResponseEntity<List<PerformanceReview>> getAllPerformanceReviews() {
        return ResponseEntity.ok(performanceReviewService.getAllPerformanceReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerformanceReview> getPerformanceReviewById(@PathVariable String id) {
        return performanceReviewService.getPerformanceReviewById(id)
                .map(review -> {
                    review.calculateOverallScore();
                    return ResponseEntity.ok(review);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PerformanceReview> createPerformanceReview(@RequestBody PerformanceReviewRequest req) {
        PerformanceReview saved = performanceReviewService.createPerformanceReview(req);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerformanceReview> updatePerformanceReview(@PathVariable String id,
                                                                     @RequestBody PerformanceReviewRequest req) {
        PerformanceReview updated = performanceReviewService.updateReview(id, req);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerformanceReview(@PathVariable String id) {
        performanceReviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids){
        performanceReviewService.bulkDelete(ids);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<PerformanceReview>> searchPerformance(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit
    ){
        try{
            List<PerformanceReview> results = luceneIndexService.search("performanceReviews",q,null,limit);
            logger.info("Tìm kiếm kết quả thống kê với từ khóa '{}', kết quả : {}", q, results.size());
            return ResponseEntity.ok(results);
        }catch (Exception e){
            logger.error("Lỗi khi tìm kiếm thống kê với từ khóa: {}",q,e);
            return ResponseEntity.internalServerError().build();
        }
    }
}