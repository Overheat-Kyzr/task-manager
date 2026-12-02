package com.team.task_manager.benchmark;

import com.team.task_manager.repository.task.entity.TaskDto;
import com.team.task_manager.service.task.TaskSorter;
import com.team.task_manager.service.task.entity.sort.SortAlgorithm;
import com.team.task_manager.service.task.entity.sort.SortDirection;
import com.team.task_manager.service.task.entity.sort.TaskSortField;
import com.team.task_manager.service.algorithm.tree.BinarySearchTree;
import com.team.task_manager.service.algorithm.tree.TaskPrefixTree;
import com.team.task_manager.service.algorithm.search.LinearSearch;
import com.team.task_manager.service.algorithm.search.BinarySearch;
import com.team.task_manager.jooq.generated.enums.TaskStatus;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.OffsetDateTime;

public class Benchmark {
    private static final int[] SIZES = {100, 500, 1000, 5000, 10000, 50000};
    private static final int TOP_N = 10;

    public static void main(String[] args) {
        for (int size : SIZES) {
            System.out.println("\n--------------------------------------------------");
            System.out.println("Размер входных данных: " + size + " задач");
            System.out.println("--------------------------------------------------");
            
            List<TaskDto> randomTasks = generateTasks(size, "random");

            System.out.println("Сортировки");
            benchmarkSort(randomTasks);

            System.out.println("Top-N через сортировку");
            benchmarkTopNBySort(randomTasks);

            System.out.println("Top-N через BST");
            benchmarkTopNByBST(randomTasks);

            System.out.println("Поиск по названию");
            benchmarkSearch(randomTasks, "Task 52");
        }
    }

    private static void benchmarkSort(List<TaskDto> tasks) {
        TaskSorter sorter = new TaskSorter();

        runAndPrint("QuickSort", () -> 
            sorter.sort(tasks,
                        SortAlgorithm.QUICK,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));

        runAndPrint("MergeSort", () -> 
            sorter.sort(tasks,
                        SortAlgorithm.MERGE,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));

        runAndPrint("InsertionSort", () -> 
            sorter.sort(tasks,
                        SortAlgorithm.INSERTION,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));
    }

    private static void benchmarkTopNBySort(List<TaskDto> tasks) {
        TaskSorter sorter = new TaskSorter();
        runAndPrint("Top-N (QuickSort)", () -> {
            List<TaskDto> sorted = sorter.sort(tasks,
                                               SortAlgorithm.QUICK,
                                               TaskSortField.PRIORITY,
                                               SortDirection.DESC);
            sorted.subList(0, Math.min(TOP_N, sorted.size()));
        });
    }

    private static void benchmarkTopNByBST(List<TaskDto> tasks) {
        Comparator<TaskDto> bstComparator = Comparator
                .comparing(TaskDto::priority, Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(TaskDto::deadline, Comparator.nullsFirst(Comparator.reverseOrder()))
                .thenComparing(TaskDto::id, Comparator.nullsFirst(Comparator.reverseOrder()));
        BinarySearchTree<TaskDto> bst = new BinarySearchTree<>(bstComparator);

        long startInsert = System.nanoTime();
        for (TaskDto task : tasks) {
            bst.insert(task);
        }
        long endInsert = System.nanoTime();

        long startSearch = System.nanoTime();
        bst.getTopN(TOP_N);
        long endSearch = System.nanoTime();

        System.out.printf("Вставка: %6.2f мс | Выборка Top-%d: %6.2f мс%n", 
                (endInsert - startInsert) / 1_000_000.0, 
                TOP_N,
                (endSearch - startSearch) / 1_000_000.0);
    }

    private static void benchmarkSearch(List<TaskDto> tasks, String query) {
        runAndPrint("LinearSearch", () -> LinearSearch.search(tasks, query));

        TaskSorter sorter = new TaskSorter();
        List<TaskDto> sorted = sorter.sort(tasks,
                                               SortAlgorithm.QUICK,
                                               TaskSortField.NAME,
                                               SortDirection.ASC);
        runAndPrint("BinarySearch", () -> BinarySearch.search(sorted, query));

        TaskPrefixTree trie = new TaskPrefixTree();
        for (TaskDto task : tasks) trie.insert(task);
        runAndPrint("PrefixTree", () -> trie.search(query));
    }

    private static void runAndPrint(String name, Runnable action) {
        long start = System.nanoTime();
        action.run();
        long end = System.nanoTime();
        System.out.printf("%s: %6.2f мс%n", name, (end - start) / 1_000_000.0);
    }

    private static List<TaskDto> generateTasks(int count, String type) {
        List<TaskDto> tasks = new ArrayList<>();
        Random random = new Random(42);
        OffsetDateTime now = OffsetDateTime.now();

        for (int i = 0; i < count; i++) {
            int priority = random.nextInt(11);
            
            if (type.equals("sorted")) {
                priority = i; 
            }

            TaskDto task = new TaskDto(
                    (long) i,
                    1L,
                    "Task " + i,
                    "Description",
                    priority,
                    TaskStatus.todo,
                    now.plusDays(random.nextInt(30)),
                    now,
                    now,
                    List.of()
            );
            tasks.add(task);
        }
        return tasks;
    }
}