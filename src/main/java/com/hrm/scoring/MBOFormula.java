package com.hrm.scoring;

import org.springframework.stereotype.Component;

@Component("MBO")
public class MBOFormula implements TaskScoringStrategy {
    @Override
    public double calculate(double actual,
                            double target,
                            double weight) {
        if (actual >= target) {
            return weight;
        }
        return 0;
    }
}
