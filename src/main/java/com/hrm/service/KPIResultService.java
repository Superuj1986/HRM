package com.hrm.service;

import com.hrm.kafka.producer.CalculationProducer;
import com.hrm.model.KPIResult;
import com.hrm.repository.KPIResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KPIResultService {
    private final KPIResultRepository kpiResultRepository;
    private final CalculationProducer calculationProducer;

    @Autowired
    public KPIResultService(KPIResultRepository kpiResultRepository,
                            CalculationProducer calculationProducer) {
        this.kpiResultRepository = kpiResultRepository;
        this.calculationProducer = calculationProducer;
    }
//    public KPIResult record(KPIResult kpiResult) {
//        kpiResult.setRecordedAt(LocalDateTime.now());
//        KPIResult saved = kpiResultRepository.save(kpiResult);
//        kpiProducer.sendKPICreated(saved);
//        return saved;
//    }
    public List<KPIResult> getByAssignment(String assignmentId) {
        return kpiResultRepository.findByAssignmentId(assignmentId);
    }
}
