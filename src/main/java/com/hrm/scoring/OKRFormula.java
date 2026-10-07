package com.hrm.scoring;

import org.springframework.stereotype.Component;

@Component("OKR")
public class OKRFormula implements TaskScoringStrategy {
    @Override
    public double calculate(double actual,
                            double target,
                            double weight) {
        if (target <= 0) return 0;

        double ratio = actual / target;

        if (ratio >= 1) return weight;
        if (ratio >= 0.7) return weight * 0.8;
        if (ratio >= 0.4) return weight * 0.5;

        return 0;
    }
}
