package com.hrm.scoring;

import org.springframework.stereotype.Component;

@Component("BSC")
public class BSCFormula implements TaskScoringStrategy {
    @Override
    public double calculate(double actual,
                            double target,
                            double weight) {
        if (target <= 0) return 0;

        double score = actual / target;
        score = Math.min(score, 1.2);

        return score * weight;
    }
}
