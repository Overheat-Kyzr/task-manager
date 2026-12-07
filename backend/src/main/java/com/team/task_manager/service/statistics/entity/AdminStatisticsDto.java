package com.team.task_manager.service.statistics.entity;

public record AdminStatisticsDto(
        long users,
        TaskStatisticsDto tasks
) {
}
