package com.team.task_manager.service.task;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.team.task_manager.jooq.generated.enums.TaskStatus;
import com.team.task_manager.repository.task.entity.TaskDto;
import com.team.task_manager.service.task.entity.filter.TaskFilterCriteria;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaskFilterTest {
    private final TaskFilter filter = new TaskFilter();
    private final OffsetDateTime deadline = OffsetDateTime.parse("2026-12-10T12:00:00Z");
    private final TaskDto planned = new TaskDto(
            1L,
            10L,
            "Первая",
            "",
            5,
            TaskStatus.planned,
            deadline,
            null,
            null
    );
    private final TaskDto completed = new TaskDto(
            2L,
            10L,
            "Вторая",
            "",
            10,
            TaskStatus.completed,
            null,
            null,
            null
    );
    private final List<TaskDto> tasks = List.of(planned, completed);

    // Проверяет сохранение всех задач при отсутствии фильтров
    @Test
    void returnsAllTasksWithoutFilters() {
        var criteria = new TaskFilterCriteria(
                null,
                null,
                null,
                null
        );

        assertEquals(tasks, filter.filter(tasks, criteria));
    }

    // Проверяет отбор задач по статусу
    @Test
    void filtersByStatus() {
        var criteria = new TaskFilterCriteria(
                TaskStatus.completed,
                null,
                null,
                null
        );

        assertEquals(List.of(completed), filter.filter(tasks, criteria));
    }

    // Проверяет отбор задач по приоритету
    @Test
    void filtersByPriority() {
        var criteria = new TaskFilterCriteria(
                null,
                5,
                null,
                null
        );

        assertEquals(List.of(planned), filter.filter(tasks, criteria));
    }

    // Проверяет включение границ диапазона и исключение задач без дедлайна
    @Test
    void includesDeadlineAtRangeBoundaryAndExcludesMissingDeadline() {
        var criteria = new TaskFilterCriteria(
                null,
                null,
                deadline,
                deadline
        );

        assertEquals(List.of(planned), filter.filter(tasks, criteria));
    }

    // Проверяет исключение задач со сроком вне диапазона
    @Test
    void excludesDeadlinesOutsideRange() {
        var criteria = new TaskFilterCriteria(
                null,
                null,
                deadline.plusDays(1),
                deadline.plusDays(2)
        );

        assertEquals(List.of(), filter.filter(tasks, criteria));
    }

    // Проверяет совместное применение статуса, приоритета и диапазона дат
    @Test
    void combinesAllFilters() {
        var criteria = new TaskFilterCriteria(
                TaskStatus.planned,
                5,
                deadline.minusDays(1),
                deadline.plusDays(1)
        );

        assertEquals(List.of(planned), filter.filter(tasks, criteria));
    }
}
