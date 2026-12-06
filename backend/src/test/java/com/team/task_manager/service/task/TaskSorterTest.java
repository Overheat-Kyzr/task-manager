package com.team.task_manager.service.task;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.team.task_manager.jooq.generated.enums.TaskStatus;
import com.team.task_manager.repository.task.entity.TaskDto;
import com.team.task_manager.service.task.entity.sort.*;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaskSorterTest {
    private final TaskSorter sorter = new TaskSorter();
    private final OffsetDateTime deadline = OffsetDateTime.parse("2026-12-10T12:00:00Z");
    private final TaskDto first = task(1L, "Alpha", 5, deadline);
    private final TaskDto second = task(2L, "beta", 10, deadline.plusDays(1));
    private final TaskDto noDeadline = task(3L, "Gamma", 5, null);

    // Проверяет сортировку задач по названию без учёта регистра
    @Test
    void sortsByNameIgnoringCase() {
        var result = sorter.sort(
                List.of(second, first), SortAlgorithm.MERGE, TaskSortField.NAME, SortDirection.ASC
        );

        assertEquals(List.of(first, second), result);
    }

    // Проверяет сортировку названий по убыванию
    @Test
    void sortsByNameDescending() {
        var result = sorter.sort(
                List.of(first, second), SortAlgorithm.MERGE, TaskSortField.NAME, SortDirection.DESC
        );

        assertEquals(List.of(second, first), result);
    }

    // Проверяет сортировку задач по убыванию приоритета
    @Test
    void sortsByPriorityDescending() {
        var result = sorter.sort(
                List.of(first, second), SortAlgorithm.QUICK, TaskSortField.PRIORITY,
                SortDirection.DESC
        );

        assertEquals(List.of(second, first), result);
    }

    // Проверяет сортировку по дедлайну с отсутствующим сроком в конце
    @Test
    void sortsByDeadlineWithMissingDeadlineLast() {
        var result = sorter.sort(
                List.of(noDeadline, second, first), SortAlgorithm.INSERTION, TaskSortField.DEADLINE,
                SortDirection.ASC
        );

        assertEquals(List.of(first, second, noDeadline), result);
    }

    // Проверяет порядок по дедлайну при одинаковом приоритете
    @Test
    void usesDeadlineToBreakPriorityTie() {
        TaskDto earlier = task(4L, "Earlier", 5, deadline.minusDays(1));
        var result = sorter.sort(
                List.of(noDeadline, first, earlier), SortAlgorithm.MERGE, TaskSortField.PRIORITY,
                SortDirection.DESC
        );

        assertEquals(List.of(earlier, first, noDeadline), result);
    }

    private static TaskDto task(
            Long id,
            String name,
            int priority,
            OffsetDateTime deadline
    ) {
        return new TaskDto(
                id,
                10L,
                name,
                "",
                priority,
                TaskStatus.planned,
                deadline,
                null,
                null
        );
    }
}
