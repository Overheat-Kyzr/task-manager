package com.team.task_manager.service.algorithm;

public record AlgorithmResult<T>(
        T result,
        double executionTimeMs
) {
}
