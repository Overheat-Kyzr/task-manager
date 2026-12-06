package com.team.task_manager.service.algorithm.sort;

import static org.junit.jupiter.api.Assertions.*;

import com.team.task_manager.controller.error.exception.sort.EmptyTaskListException;
import com.team.task_manager.controller.error.exception.sort.NullComparatorException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class InsertionSorterTest {
    private final InsertionSorter<Integer> sorter = new InsertionSorter<>();

    // Проверяет сортировку чисел по возрастанию
    @Test
    void sortsNumbersAscending() {
        List<Integer> numbers = List.of(3, 1, 2);

        assertEquals(List.of(1, 2, 3), sorter.sort(numbers, Comparator.naturalOrder()));
    }

    // Проверяет сортировку чисел по убыванию
    @Test
    void sortsNumbersDescending() {
        assertEquals(List.of(3, 2, 1), sorter.sort(List.of(1, 3, 2), Comparator.reverseOrder()));
    }

    // Проверяет сохранение повторяющихся значений
    @Test
    void keepsRepeatedNumbers() {
        assertEquals(
                List.of(1, 2, 2, 3), sorter.sort(List.of(2, 3, 2, 1), Comparator.naturalOrder())
        );
    }

    // Проверяет сортировку одинаковых чисел
    @Test
    void sortsEqualNumbers() {
        assertEquals(List.of(5, 5, 5), sorter.sort(List.of(5, 5, 5), Comparator.naturalOrder()));
    }

    // Проверяет сортировку пустого списка
    @Test
    void handlesEmptyList() {
        assertEquals(List.of(), sorter.sort(List.of(), Comparator.naturalOrder()));
    }

    // Проверяет сортировку списка из одного числа
    @Test
    void handlesSingleNumber() {
        assertEquals(List.of(7), sorter.sort(List.of(7), Comparator.naturalOrder()));
    }

    // Проверяет неизменность исходного списка после сортировки
    @Test
    void doesNotChangeOriginalList() {
        List<Integer> numbers = new ArrayList<>(List.of(3, 1, 2));

        sorter.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(3, 1, 2), numbers);
    }

    // Проверяет исключение при null вместо списка
    @Test
    void rejectsNullList() {
        assertThrows(
                EmptyTaskListException.class, () -> sorter.sort(null, Comparator.naturalOrder())
        );
    }

    // Проверяет исключение при null вместо компаратора
    @Test
    void rejectsNullComparator() {
        assertThrows(NullComparatorException.class, () -> sorter.sort(List.of(1), null));
    }
}
