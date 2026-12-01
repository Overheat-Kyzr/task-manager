package com.team.task_manager.repository.user;

import static org.junit.jupiter.api.Assertions.*;

import com.team.task_manager.repository.user.entity.UserDto;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserRepositoryTest {
    @Autowired
    private UserRepository repository;

    // Проверяет сохранение пользователя и получение по ID
    @Test
    void createsAndFindsUserById() {
        String username = "user-" + UUID.randomUUID();

        UserDto created = repository.create(username, "test-hash");
        UserDto saved = repository.findById(created.id())
                .orElseThrow();

        assertNotNull(created.id());
        assertNotNull(created.createdAt());
        assertEquals(created, saved);
        assertEquals(username, saved.username());
        assertEquals("test-hash", saved.passwordHash());
    }

    // Проверяет поиск пользователя по имени
    @Test
    void findsUserByUsername() {
        String username = "user-" + UUID.randomUUID();
        UserDto created = repository.create(username, "test-hash");

        assertEquals(
                created, repository.findByUsername(username)
                        .orElseThrow()
        );
    }

    // Проверяет пустой результат для отсутствующего пользователя
    @Test
    void returnsEmptyForMissingUser() {
        assertTrue(
                repository.findById(-1L)
                        .isEmpty()
        );
        assertTrue(
                repository.findByUsername("missing-" + UUID.randomUUID())
                        .isEmpty()
        );
    }

    // Проверяет ограничение уникальности имени пользователя в БД
    @Test
    void rejectsDuplicateUsername() {
        String username = "user-" + UUID.randomUUID();
        repository.create(username, "first-hash");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> repository.create(username, "second-hash")
        );
    }
}
