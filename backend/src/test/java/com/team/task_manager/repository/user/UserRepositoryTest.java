package com.team.task_manager.repository.user;

import static com.team.task_manager.jooq.generated.Tables.USERS;
import static com.team.task_manager.jooq.generated.Tables.TASKS;
import static com.team.task_manager.jooq.generated.Tables.TASK_MEMBERS;
import static com.team.task_manager.jooq.generated.enums.TaskMemberRole.editor;
import static com.team.task_manager.jooq.generated.enums.UserRole.ADMIN;
import static org.junit.jupiter.api.Assertions.*;

import com.team.task_manager.repository.user.entity.UserDto;
import com.team.task_manager.repository.user.entity.UserRole;
import java.util.UUID;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserRepositoryTest {
    @Autowired
    private UserRepository repository;
    @Autowired
    private DSLContext dsl;

    // Проверяет количество пользователей в пустой БД и после создания аккаунта
    @Test
    void countsUsers() {
        assertEquals(0, repository.count());
        repository.create("count-" + UUID.randomUUID(), "test-hash");
        assertEquals(1, repository.count());
    }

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
        assertEquals(UserRole.USER, saved.role());
    }

    // Проверяет чтение роли администратора из БД
    @Test
    void readsAdminRole() {
        String username = "admin-" + UUID.randomUUID();
        UserDto created = repository.create(username, "test-hash");
        dsl.update(USERS)
                .set(USERS.ROLE, ADMIN)
                .where(USERS.ID.eq(created.id()))
                .execute();

        assertEquals(
                UserRole.ADMIN, repository.findById(created.id())
                        .orElseThrow()
                        .role()
        );
        assertEquals(
                UserRole.ADMIN, repository.findByUsername(username)
                        .orElseThrow()
                        .role()
        );
        assertTrue(
                repository.findAll()
                        .stream()
                        .anyMatch(
                                user -> user.id()
                                        .equals(created.id()) && user.role() == UserRole.ADMIN
                        )
        );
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

    // Проверяет список пользователей по ID и повторное удаление
    @Test
    void listsAndDeletesUsers() {
        UserDto first = repository.create("first-" + UUID.randomUUID(), "first-hash");
        UserDto second = repository.create("second-" + UUID.randomUUID(), "second-hash");

        List<UserDto> users = repository.findAll();
        assertTrue(users.containsAll(List.of(first, second)));
        assertEquals(
                users.stream()
                        .map(UserDto::id)
                        .sorted()
                        .toList(),
                users.stream()
                        .map(UserDto::id)
                        .toList()
        );

        repository.deleteById(first.id());
        repository.deleteById(first.id());

        assertTrue(
                repository.findById(first.id())
                        .isEmpty()
        );
        assertEquals(
                second, repository.findById(second.id())
                        .orElseThrow()
        );
        assertFalse(
                repository.findAll()
                        .contains(first)
        );
    }

    // Проверяет запрет удаления создателя задачи
    @Test
    void rejectsDeletingTaskCreator() {
        UserDto user = repository.create("owner-" + UUID.randomUUID(), "hash");
        dsl.insertInto(TASKS)
                .set(TASKS.CREATED_BY_USER_ID, user.id())
                .set(TASKS.NAME, "Задача")
                .set(TASKS.PRIORITY, 5)
                .execute();

        assertThrows(DataIntegrityViolationException.class, () -> repository.deleteById(user.id()));
    }

    // Проверяет запрет удаления участника чужой задачи
    @Test
    void rejectsDeletingTaskMember() {
        UserDto owner = repository.create("owner-" + UUID.randomUUID(), "hash");
        UserDto member = repository.create("member-" + UUID.randomUUID(), "hash");
        Long taskId = dsl.insertInto(TASKS)
                .set(TASKS.CREATED_BY_USER_ID, owner.id())
                .set(TASKS.NAME, "Общая задача")
                .set(TASKS.PRIORITY, 5)
                .returningResult(TASKS.ID)
                .fetchSingle(TASKS.ID);
        dsl.insertInto(TASK_MEMBERS)
                .set(TASK_MEMBERS.TASK_ID, taskId)
                .set(TASK_MEMBERS.USER_ID, member.id())
                .set(TASK_MEMBERS.ROLE, editor)
                .execute();

        assertThrows(
                DataIntegrityViolationException.class, () -> repository.deleteById(member.id())
        );
    }
}
