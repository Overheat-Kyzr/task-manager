package com.team.task_manager.service.algorithm.tree;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class BinarySearchTreeTest {
    private final BinarySearchTree<Integer> tree = new BinarySearchTree<>(
            Comparator.<Integer>naturalOrder()
    );

    // Проверяет пустое состояние нового дерева
    @Test
    void newTreeIsEmpty() {
        assertTrue(tree.isEmpty());
        assertNull(tree.getMax());
        assertNull(tree.removeMax());
        assertEquals(List.of(), tree.getTopN(3));
    }

    // Проверяет получение максимума и нескольких наибольших значений
    @Test
    void returnsLargestNumbers() {
        tree.insert(2);
        tree.insert(1);
        tree.insert(3);

        assertEquals(List.of(3, 2), tree.getTopN(2));
        assertEquals(3, tree.getMax());
        assertFalse(tree.isEmpty());
    }

    // Проверяет удаление максимума и сохранность остальных значений
    @Test
    void removesLargestNumber() {
        tree.insert(2);
        tree.insert(1);
        tree.insert(3);

        assertEquals(3, tree.removeMax());
        assertEquals(2, tree.getMax());
        assertEquals(List.of(2, 1), tree.getTopN(5));
    }

    // Проверяет пустое состояние после удаления всех значений
    @Test
    void becomesEmptyAfterRemovingAllNumbers() {
        tree.insert(1);

        assertEquals(1, tree.removeMax());
        assertTrue(tree.isEmpty());
        assertNull(tree.removeMax());
    }

    // Проверяет сохранение повторяющихся значений
    @Test
    void keepsRepeatedNumbers() {
        tree.insert(2);
        tree.insert(2);
        tree.insert(1);

        assertEquals(List.of(2, 2, 1), tree.getTopN(10));
        assertEquals(2, tree.removeMax());
        assertEquals(List.of(2, 1), tree.getTopN(10));
    }

    // Проверяет последовательную вставку и удаление чисел
    @Test
    void handlesSequentialInsertionsAndRemovals() {
        for (int number = 1; number <= 10; number++) {
            tree.insert(number);
        }

        for (int number = 10; number >= 1; number--) {
            assertEquals(number, tree.removeMax());
        }
        assertTrue(tree.isEmpty());
    }

    // Проверяет порядок значений согласно переданному компаратору
    @Test
    void usesProvidedComparator() {
        BinarySearchTree<Integer> reversed = new BinarySearchTree<>(
                Comparator.<Integer>reverseOrder()
        );
        reversed.insert(1);
        reversed.insert(2);
        reversed.insert(3);

        assertEquals(List.of(1, 2), reversed.getTopN(2));
        assertEquals(1, reversed.removeMax());
    }
}
