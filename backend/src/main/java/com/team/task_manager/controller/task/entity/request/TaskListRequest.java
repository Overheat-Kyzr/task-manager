package com.team.task_manager.controller.task.entity.request;

import com.team.task_manager.controller.task.entity.TaskApiStatus;
import com.team.task_manager.service.task.entity.sort.SortDirection;
import com.team.task_manager.service.task.entity.sort.TaskSortField;
import java.time.OffsetDateTime;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;

public record TaskListRequest(
        TaskApiStatus status,
        Integer priority,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        OffsetDateTime deadlineFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        OffsetDateTime deadlineTo,
        Set<Long> tagIds,
        TaskSortField sortBy,
        SortDirection direction
) {
    public TaskListRequest {
        direction = direction == null ? SortDirection.ASC : direction;
    }
}
