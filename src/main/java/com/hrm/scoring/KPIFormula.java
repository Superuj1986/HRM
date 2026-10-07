package com.hrm.scoring;

import org.springframework.stereotype.Component;

@Component("KPI")
public class KPIFormula implements TaskScoringStrategy {
    @Override
    public double calculate(double actual,
                            double target,
                            double weight) {
        if (target <= 0 || weight <= 0) return 0;
        return Math.min(actual / target, 1.0) * weight;
    }
}
