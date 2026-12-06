package com.team.task_manager.service.algorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class AlgorithmTimerTest {
    // Проверяет однократный запуск функции, её результат и неотрицательное время
    @Test
    void measuresFunctionAndReturnsItsResult() {
        AtomicInteger calls = new AtomicInteger();

        var result = AlgorithmTimer.measure(calls::incrementAndGet);

        assertEquals(
                1, result.result()
                        .intValue()
        );
        assertEquals(1, calls.get());
        assertTrue(result.executionTimeMs() >= 0);
    }

    // Проверяет передачу исходного исключения вызывающему коду
    @Test
    void propagatesFunctionException() {
        IllegalArgumentException expected = new IllegalArgumentException("Invalid input");

        var exception = assertThrows(
                IllegalArgumentException.class, () -> AlgorithmTimer.measure(() -> {
                    throw expected;
                })
        );

        assertSame(expected, exception);
    }
}
