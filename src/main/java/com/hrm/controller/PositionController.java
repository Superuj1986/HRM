package com.hrm.controller;

import com.hrm.lucene.LuceneIndexService;
import com.hrm.model.Position;
import com.hrm.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {
    private final PositionService positionService;
    private final LuceneIndexService luceneIndexService;
    private static final Logger logger = LoggerFactory.getLogger(PositionController.class);

    @Autowired
    public PositionController(PositionService positionService, LuceneIndexService luceneIndexService) {
        this.positionService = positionService;
        this.luceneIndexService = luceneIndexService;
    }

    @GetMapping
    public ResponseEntity<List<Position>> getAllPositions() {
        List<Position> positions = positionService.getAllPositions();
        logger.info("Lấy danh sách toàn bộ chức vụ, tổng số: {}", positions.size());
        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Position> getPositionById(@PathVariable String id) {
        return positionService.getPositionById(id)
                .map(pos -> {
                    logger.info("Lấy chức vụ theo ID: {}", id);
                    return ResponseEntity.ok(pos);
                })
                .orElseGet(() -> {
                    logger.warn("Không tìm thấy chức vụ với ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<Position> createPosition(@RequestBody Position position) {
        Position saved = positionService.createPosition(position);
        logger.info("Tạo chức vụ mới với ID: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/bulk")
    public List<Position> addMultiplePositions(@RequestBody List<Position> positions) {
        List<Position> savedList = positionService.createPositions(positions);
        logger.info("Tạo hàng loạt chức vụ, số lượng: {}", savedList.size());
        return savedList;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Position> updatePosition(@PathVariable String id, @RequestBody Position position) {
        Position updated = positionService.updatePosition(id, position);
        if (updated != null) {
            logger.info("Cập nhật chức vụ với ID: {}", id);
            return ResponseEntity.ok(updated);
        } else {
            logger.warn("Không tìm thấy chức vụ để cập nhật. ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePosition(@PathVariable String id) {
        positionService.deletePosition(id);
        logger.info("Xóa chức vụ với ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            logger.warn("Yêu cầu xóa chức vụ nhưng danh sách ID rỗng");
            return ResponseEntity.noContent().build();
        }
        positionService.bulkDelete(ids);
        logger.info("Xóa hàng loạt chức vụ, số lượng: {}", ids.size());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Position>> searchPosition(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Position> results = luceneIndexService.search("positions", q, null, limit);
            logger.info("Tìm kiếm chức vụ với từ khóa '{}', kết quả: {}", q, results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            logger.error("Lỗi khi tìm kiếm chức vụ với từ khóa: {}", q, e);
            return ResponseEntity
                    .internalServerError()
                    .body(Collections.singletonList(
                            new Position("error", e.getMessage(), null)
                    ));
        }
    }
}
