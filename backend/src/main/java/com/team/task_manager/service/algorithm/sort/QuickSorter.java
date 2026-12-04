package com.team.task_manager.service.algorithm.sort;

import com.team.task_manager.controller.error.exception.sort.EmptyTaskListException;
import com.team.task_manager.controller.error.exception.sort.NullComparatorException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class QuickSorter<T> implements Sorter<T> {

    @Override
    public List<T> sort(
            List<T> items,
            Comparator<T> comparator
    ) {
        if (items == null) {
            throw new EmptyTaskListException();
        }
        if (comparator == null) {
            throw new NullComparatorException();
        }

        // Результат сортировки
        List<T> result = new ArrayList<>(items);

        quickSort(result, 0, result.size() - 1, comparator);

        return result;
    }

    private void quickSort(
            List<T> list,
            int left,
            int right,
            Comparator<T> comparator
    ) {
        while (left < right) {
            T pivot = list.get(
                    ThreadLocalRandom.current()
                            .nextInt(left, right + 1)
            );
            int less = left;
            int current = left;
            int greater = right;

            // Элементы, равные опорному, повторно не сортируются
            while (current <= greater) {
                int comparison = comparator.compare(list.get(current), pivot);
                if (comparison < 0) {
                    swap(list, current, less);
                    current++;
                    less++;
                } else if (comparison > 0) {
                    swap(list, current, greater);
                    greater--;
                } else {
                    current++;
                }
            }

            if (less - left < right - greater) {
                quickSort(list, left, less - 1, comparator);
                left = greater + 1;
            } else {
                quickSort(list, greater + 1, right, comparator);
                right = less - 1;
            }
        }
    }

    // Смена значений переменных
    private void swap(
            List<T> list,
            int i,
            int j
    ) {
        if (i == j) {
            return;
        }
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
