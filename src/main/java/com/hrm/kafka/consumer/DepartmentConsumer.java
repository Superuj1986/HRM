package com.hrm.kafka.consumer;
import com.hrm.events.PositionDeletedEvent;
import com.hrm.model.Department;
import com.hrm.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DepartmentConsumer {
    private static final Logger logger = LoggerFactory.getLogger(DepartmentConsumer.class);
    private final DepartmentRepository departmentRepository;

    public DepartmentConsumer(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }
    @KafkaListener(topics = "department-events")

    @KafkaListener(topics = "position-events", groupId = "department-service")
    public void handlePositionDeleted(PositionDeletedEvent event) {
        String positionId = event.getPositionId();
        logger.info("DepartmentService nhận POSITION_DELETED: {}", positionId);

        List<Department> departments = departmentRepository.findByPositions_Id(positionId);
        for (Department dept : departments) {
            dept.getPositions().removeIf(pos -> pos != null && positionId.equals(pos.getId()));
            departmentRepository.save(dept);
            logger.info("✅ Đã xóa position {} khỏi department {}", positionId, dept.getId());
        }
    }
}