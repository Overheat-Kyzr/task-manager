package com.team.task_manager.controller.statistics;

import com.team.task_manager.controller.statistics.entity.response.AdminStatisticsResponse;
import com.team.task_manager.controller.statistics.entity.response.TaskStatisticsResponse;
import com.team.task_manager.service.statistics.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping
    public AdminStatisticsResponse getStatistics() {
        var statistics = statisticsService.getGeneralStatistics();
        return new AdminStatisticsResponse(
                statistics.users(),
                new TaskStatisticsResponse(statistics.tasks())
        );
    }
}
