package com.hrm.kafka.consumer;

import com.hrm.events.TaskResultRecordedEvent;
import com.hrm.model.TaskAssignment;
import com.hrm.model.TaskMaster;
import com.hrm.model.TaskScore;
import com.hrm.repository.TaskAssignmentRepository;
import com.hrm.repository.TaskMasterRepository;
import com.hrm.repository.TaskScoreRepository;
import com.hrm.scoring.TaskScoringStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CalculationConsumer {
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final TaskMasterRepository taskMasterRepository;
    private final TaskScoreRepository taskScoreRepository;
    private final Map<String, TaskScoringStrategy> taskScoringStrategyMap;

    @Autowired
    public CalculationConsumer(TaskAssignmentRepository taskAssignmentRepository,
                               TaskMasterRepository kPIMasterRepository,
                               TaskScoreRepository kPIScoreRepository,
                               Map<String, TaskScoringStrategy> kpiScoringStrategyMap) {
        this.taskAssignmentRepository = taskAssignmentRepository;
        this.taskMasterRepository = kPIMasterRepository;
        this.taskScoreRepository = kPIScoreRepository;
        this.taskScoringStrategyMap = kpiScoringStrategyMap;
    }
    @KafkaListener(topics = "performance-calculation",groupId = "kpi-result-group")
    public void calculate(TaskResultRecordedEvent event){
        TaskAssignment a = taskAssignmentRepository
                .findById(event.getAssignmentId())
                .orElseThrow();

        TaskMaster kpi = taskMasterRepository
                .findById(a.getKpiId())
                .orElseThrow();

        TaskScoringStrategy strategy =
                taskScoringStrategyMap.get(kpi.getScoringType());

        double finalScore = strategy.calculate(
                event.getActualValue(),
                a.getTargetValue(),
                a.getWeight()
        );

        TaskScore score = new TaskScore();
        score.setEmployeeId(a.getEmployeeId());
        score.setDepartmentId(a.getDepartmentId());
        score.setPeriod(a.getPeriod());
        score.setFinalScore(finalScore);
        score.setCalculatedAt(LocalDateTime.now());

        taskScoreRepository.save(score);
    }

}
