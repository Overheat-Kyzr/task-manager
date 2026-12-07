package com.team.task_manager.controller.statistics.entity.response;

public record AdminStatisticsResponse(
        long users,
        TaskStatisticsResponse tasks
) {
}
