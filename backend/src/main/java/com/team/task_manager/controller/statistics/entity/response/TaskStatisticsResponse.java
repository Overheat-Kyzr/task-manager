package com.team.task_manager.controller.statistics.entity.response;

import com.team.task_manager.service.statistics.entity.TaskStatisticsDto;
import java.util.Map;

public record TaskStatisticsResponse(
        long total,
        long completed,
        long started,
        long planned,
        Map<Integer, Long> priorityDistribution
) {
    public TaskStatisticsResponse(
            TaskStatisticsDto statistics
    ) {
        this(
                statistics.total(), statistics.completed(), statistics.started(),
                statistics.planned(), statistics.priorityDistribution()
        );
    }
}
