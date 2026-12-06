package com.team.task_manager.service.algorithm.tree;

import static org.junit.jupiter.api.Assertions.*;

import com.team.task_manager.jooq.generated.enums.TaskStatus;
import com.team.task_manager.repository.task.entity.TaskDto;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaskPrefixTreeTest {
    private final TaskPrefixTree tree = new TaskPrefixTree();
    private final TaskDto report = task(1L, "Подготовить отчёт");

    // Проверяет поиск задачи по началу слова в названии
    @Test
    void findsTaskByWordPrefix() {
        tree.insert(report);

        assertEquals(List.of(report), tree.search("отч"));
    }

    // Проверяет поиск независимо от регистра и лишних пробелов
    @Test
    void ignoresCaseAndExtraSpaces() {
        tree.insert(report);

        assertEquals(List.of(report), tree.search("  ОТЧЁТ  "));
    }

    // Проверяет обязательное совпадение всех префиксов из запроса
    @Test
    void requiresAllSearchWords() {
        tree.insert(report);
        tree.insert(task(2L, "Проверить отчёт"));

        assertEquals(List.of(report), tree.search("отч подг"));
        assertEquals(List.of(), tree.search("отч письмо"));
    }

    // Проверяет отсутствие повторов задачи в результатах поиска
    @Test
    void returnsTaskOnlyOnce() {
        TaskDto task = task(1L, "Отчёт отчёт отчётный");
        tree.insert(task);
        tree.insert(task);

        assertEquals(List.of(task), tree.search("отч"));
    }

    // Проверяет сохранение разных задач с одинаковым названием
    @Test
    void returnsDifferentTasksWithSameName() {
        TaskDto first = task(1L, "Подготовить отчёт");
        TaskDto second = task(2L, "Подготовить отчёт");
        tree.insert(first);
        tree.insert(second);

        assertEquals(List.of(first, second), tree.search("отч"));
    }

    // Проверяет пустой результат при отсутствии совпадений
    @Test
    void returnsEmptyListWhenNothingMatches() {
        tree.insert(report);

        assertEquals(List.of(), tree.search("письмо"));
    }

    // Проверяет пустой результат для пустого поискового запроса
    @Test
    void returnsEmptyListForEmptyQuery() {
        tree.insert(report);

        assertEquals(List.of(), tree.search("   "));
        assertEquals(List.of(), tree.search(null));
    }

    private static TaskDto task(
            Long id,
            String name
    ) {
        return new TaskDto(
                id,
                10L,
                name,
                "",
                5,
                TaskStatus.planned,
                null,
                null,
                null
        );
    }
}
