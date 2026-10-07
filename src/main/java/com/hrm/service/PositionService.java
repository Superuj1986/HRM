package com.hrm.service;

import com.hrm.kafka.producer.PositionProducer;
import com.hrm.model.Position;
import com.hrm.repository.PositionRepository;
import com.hrm.lucene.LuceneIndexService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;
import java.util.Optional;





@Service
public class PositionService {
    private final PositionRepository positionRepository;
    private final LuceneIndexService luceneIndexService;
    private final PositionProducer positionProducer;
    private static final Logger logger = LoggerFactory.getLogger(PositionService.class);

    @Autowired
    public PositionService(PositionRepository positionRepository, LuceneIndexService luceneIndexService,
                           PositionProducer positionProducer) {
        this.positionRepository = positionRepository;
        this.luceneIndexService = luceneIndexService;
        this.positionProducer = positionProducer;
    }

    public Position createPosition(Position position) {
        Position saved = positionRepository.save(position);
        try {
            luceneIndexService.index("positions", saved);
        } catch (IOException e) {
            logger.error("Lỗi khi thêm position vào index", e);
        }
        return saved;
    }

    public List<Position> createPositions(List<Position> positions) {
        List<Position> savedList = positionRepository.saveAll(positions);
        try {
            luceneIndexService.indexBatch("positions", savedList);
        } catch (IOException e) {
            logger.error("Lỗi khi batch index positions", e);
        }
        return savedList;
    }

    public List<Position> getAllPositions() {
        return positionRepository.findAll();
    }

    public Optional<Position> getPositionById(String id) {
        return positionRepository.findById(id);
    }

    public Position updatePosition(String id, Position updatedPosition) {
        return positionRepository.findById(id).map(position -> {
            if (updatedPosition.getName() != null && !updatedPosition.getName().isEmpty()) {
                position.setName(updatedPosition.getName());
            }
            if (updatedPosition.getDescription() != null && !updatedPosition.getDescription().isEmpty()) {
                position.setDescription(updatedPosition.getDescription());
            }

            Position saved = positionRepository.save(position);
            try {
                luceneIndexService.index("positions", saved);
            } catch (IOException e) {
                logger.error("Lỗi khi cập nhật index position", e);
                throw new RuntimeException("Indexing failed", e);
            }
            return saved;
        }).orElse(null);
    }

    public void deletePosition(String id) {
        positionRepository.deleteById(id);
        try {
            luceneIndexService.delete("positions", id);
        } catch (IOException e) {
            logger.error("Lỗi khi xóa index position", e);
        }
        positionProducer.sendPositionDeleted(id);
        logger.info("🚀 Published POSITION_DELETED for position {}", id);
    }

    public void bulkDelete(List<String> ids) {
        for (String id : ids) {
            positionRepository.deleteById(id);
            try {
                luceneIndexService.delete("positions", id);
            } catch (IOException e) {
                logger.error("Lỗi khi xóa index position trong bulk delete", e);
            }
            positionProducer.sendPositionDeleted(id);
            logger.info("🚀 Published POSITION_DELETED (bulk) for position {}", id);
        }
    }

    @PostConstruct
    public void syncAllPositionsToIndex() {
        try {
            luceneIndexService.deleteAll("positions");
        } catch (IOException e) {
            logger.error("Lỗi khi xóa toàn bộ index positions", e);
            return;
        }

        List<Position> positions = getAllPositions();
        for (Position p : positions) {
            try {
                luceneIndexService.index("positions", p);
            } catch (IOException e) {
                logger.error("Lỗi khi index position", e);
            }
        }
    }
}