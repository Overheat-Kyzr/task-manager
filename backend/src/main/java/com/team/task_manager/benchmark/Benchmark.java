package com.team.task_manager.benchmark;

import com.team.task_manager.repository.task.entity.TaskDto;
import com.team.task_manager.service.task.TaskSorter;
import com.team.task_manager.service.task.entity.sort.SortAlgorithm;
import com.team.task_manager.service.task.entity.sort.SortDirection;
import com.team.task_manager.service.task.entity.sort.TaskSortField;
import com.team.task_manager.service.algorithm.tree.BinarySearchTree;
import com.team.task_manager.service.algorithm.tree.TaskPrefixTree;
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

            System.out.println("\n--- Набор данных: Случайный ---");
            List<TaskDto> randomTasks = generateTasks(size, false, false);
            benchmarkSort(randomTasks);
            List<TaskDto> sortTopN = benchmarkTopNBySort(randomTasks);
            List<TaskDto> bstTopN = benchmarkTopNByBST(randomTasks);
            checkTopNMatch(sortTopN, bstTopN);

            System.out.println("\n--- Набор данных: Отсортированный ---");
            List<TaskDto> sortedTasks = generateTasks(size, true, false);
            benchmarkSort(sortedTasks);
            benchmarkTopNByBST(sortedTasks);

            System.out.println("\n--- Набор данных: Одинаковые приоритеты ---");
            List<TaskDto> identicalTasks = generateTasks(size, false, true);
            benchmarkSort(identicalTasks);
            benchmarkTopNByBST(identicalTasks);

            System.out.println("\n--- Алгоритмы поиска ---");
            benchmarkSearch(randomTasks);
        }
    }

    private static void benchmarkSort(List<TaskDto> tasks) {
        TaskSorter sorter = new TaskSorter();

        runAndCheck("QuickSort", tasks, () -> 
            sorter.sort(tasks,
                        SortAlgorithm.QUICK,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));

        runAndCheck("MergeSort", tasks, () -> 
            sorter.sort(tasks,
                        SortAlgorithm.MERGE,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));

        runAndCheck("InsertionSort", tasks, () -> 
            sorter.sort(tasks,
                        SortAlgorithm.INSERTION,
                        TaskSortField.PRIORITY,
                        SortDirection.DESC
        ));
    }

    private static List<TaskDto> benchmarkTopNBySort(List<TaskDto> tasks) {
        TaskSorter sorter = new TaskSorter();
        long start = System.nanoTime();
        List<TaskDto> sorted = sorter.sort(tasks,
                                           SortAlgorithm.QUICK,
                                           TaskSortField.PRIORITY,
                                           SortDirection.DESC);
        List<TaskDto> topN = sorted.subList(0, Math.min(TOP_N, sorted.size()));
        long end = System.nanoTime();

        System.out.printf("  %-25s: %6.2f мс%n", "Top-N (QuickSort)", (end - start) / 1_000_000.0);

        return new ArrayList<>(topN);
    }

    private static List<TaskDto> benchmarkTopNByBST(List<TaskDto> tasks) {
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
        List<TaskDto> topN = bst.getTopN(TOP_N);
        long endSearch = System.nanoTime();

        System.out.printf("Вставка: %6.2f мс | Выборка Top-%d: %6.2f мс%n", 
                (endInsert - startInsert) / 1_000_000.0, 
                TOP_N,
                (endSearch - startSearch) / 1_000_000.0);
        
        return topN;
    }

    private static void benchmarkSearch(List<TaskDto> tasks) {
        TaskPrefixTree trie = new TaskPrefixTree();

        long startBuild = System.nanoTime();
        for (TaskDto task : tasks) trie.insert(task);
        long endBuild = System.nanoTime();

        System.out.printf("  %-25s: %6.2f мс%n", "PrefixTree (Построение)",
                         (endBuild - startBuild) / 1_000_000.0);
        
        String existQuery = "Task " + (tasks.size() / 2); 
        String missingQuery = "Task 100000"; 
        String prefixQuery = "Task"; 


        long startSearch = System.nanoTime();
        trie.search(existQuery);
        long endSearch = System.nanoTime();
        long maxTime = (endSearch - startSearch);
        System.out.printf("  %-25s: %6.2f мс%n", "PrefixTree (Поиск существующего)",
                         (endSearch - startSearch) / 1_000_000.0);
        
        startSearch = System.nanoTime();
        trie.search(missingQuery);
        endSearch = System.nanoTime();
        if (maxTime < (endSearch - startSearch)) maxTime = (endSearch - startSearch);
        System.out.printf("  %-25s: %6.2f мс%n", "PrefixTree (Поиск отсутсвующего)",
                         (endSearch - startSearch) / 1_000_000.0);
        
        startSearch = System.nanoTime();
        trie.search(prefixQuery);
        endSearch = System.nanoTime();
        if (maxTime < (endSearch - startSearch)) maxTime = (endSearch - startSearch);
        System.out.printf("  %-25s: %6.2f мс%n", "PrefixTree (Поиск префикса)",
                         (endSearch - startSearch) / 1_000_000.0);
        
        
        System.out.printf("  %-25s: %6.2f мс%n", "PrefixTree (ОБЩЕЕ время)",
                         ((endBuild - startBuild) + maxTime) / 1_000_000.0);
    }

    private static void runAndCheck(String name, List<TaskDto> originalTasks, java.util.function.Supplier<List<TaskDto>> action) {
        long start = System.nanoTime();
        List<TaskDto> result = action.get();
        long end = System.nanoTime();

        if (result.size() != originalTasks.size()) {
            System.err.println("ОШИБКА: " + name + " потерял элементы! Было " + originalTasks.size() + ", стало " + result.size());
        }

        for (int i = 0; i < result.size() - 1; i ++) {
            if (result.get(i).priority() < result.get(i + 1).priority()) {
                System.err.println("ОШИБКА: " + name + " вернул неправильный порядок!");
                break;
            }
        }

        System.out.printf("%s: %6.2f мс%n", name, (end - start) / 1_000_000.0);
    }

    private static void checkTopNMatch(List<TaskDto> sortTopN, List<TaskDto> bstTopN) {
        if (sortTopN.size() != bstTopN.size()) {
            System.err.println("ОШИБКА Top-N: разный размер!");
            return;
        }

        for (int i = 0; i < sortTopN.size(); i++) {
            if (!sortTopN.get(i).id().equals(bstTopN.get(i).id())) {
                System.err.println("ОШИБКА Top-N: результаты Sort и BST не совпадают на индексе " + i);
                break;
            }
        }
    }

    private static List<TaskDto> generateTasks(int count, boolean isSorted, boolean isIdentical) {
        List<TaskDto> tasks = new ArrayList<>();
        Random random = new Random(42);
        OffsetDateTime now = OffsetDateTime.now();

        for (int i = 0; i < count; i++) {
            int priority;
            OffsetDateTime deadline = now.plusDays(random.nextInt(30));
            
            if (isIdentical) {
                priority = 5;
                deadline = now;
            } else if (isSorted) {
                priority = i % 11;
            } else {
                priority = random.nextInt(11);
            }

            TaskDto task = new TaskDto(
                    (long) i,
                    1L,
                    "Task " + i,
                    "Description",
                    priority,
                    TaskStatus.planned,
                    deadline,
                    now,
                    now,
                    List.of()
            );
            tasks.add(task);
        }
        return tasks;
    }
}