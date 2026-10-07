package com.hrm.scoring;

public interface TaskScoringStrategy {
    double calculate(double actual, double target, double weight);
}
