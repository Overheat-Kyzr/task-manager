package com.team.task_manager.controller.entity.response;

public record AlgorithmResponse<T>(
        T result,
        double executionTimeMs
) {
}
