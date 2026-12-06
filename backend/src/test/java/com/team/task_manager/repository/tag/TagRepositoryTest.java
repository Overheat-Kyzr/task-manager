package com.team.task_manager.repository.tag;

import static com.team.task_manager.jooq.generated.Tables.USERS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.team.task_manager.jooq.generated.enums.TaskMemberRole;
import com.team.task_manager.jooq.generated.enums.TaskStatus;
import com.team.task_manager.repository.tag.entity.TagDto;
import com.team.task_manager.repository.task.TaskRepository;
import com.team.task_manager.repository.task.entity.TaskDto;
import com.team.task_manager.repository.task.member.TaskMemberRepository;
import java.util.List;
import java.util.UUID;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TagRepositoryTest {
    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskMemberRepository taskMemberRepository;

    @Autowired
    private DSLContext dsl;

    // Проверяет список тегов из миграции
    @Test
    void returnsDefaultTags() {
        assertEquals(
                List.of("Работа", "Учёба", "Личное", "Важное"), tagRepository.findAll()
                        .stream()
                        .map(TagDto::name)
                        .toList()
        );
    }

    // Проверяет получение существующего тега по ID
    @Test
    void findsTagById() {
        TagDto tag = tagRepository.findAll()
                .getFirst();

        assertEquals(
                tag, tagRepository.findById(tag.id())
                        .orElseThrow()
        );
    }

    // Проверяет пустой результат для отсутствующего тега
    @Test
    void returnsEmptyForMissingTag() {
        assertTrue(
                tagRepository.findById(-1L)
                        .isEmpty()
        );
    }

    // Проверяет добавление, чтение и удаление тега задачи
    @Test
    void addsLoadsAndDeletesTaskTag() {
        Long userId = dsl.insertInto(USERS)
                .set(USERS.USERNAME, "tag-test-" + UUID.randomUUID())
                .set(USERS.PASSWORD_HASH, "hash")
                .returning(USERS.ID)
                .fetchSingle(USERS.ID);
        TaskDto task = taskRepository.create(
                new TaskDto(
                        null,
                        userId,
                        "Task with tag",
                        "",
                        1,
                        TaskStatus.planned,
                        null,
                        null,
                        null
                )
        );
        taskMemberRepository.add(task.id(), userId, TaskMemberRole.owner);
        TagDto tag = tagRepository.findAll()
                .getFirst();

        taskRepository.addTag(task.id(), tag.id());

        assertTrue(taskRepository.taskTagExists(task.id(), tag.id()));
        assertEquals(
                List.of(tag), taskRepository.findById(task.id())
                        .orElseThrow()
                        .tags()
        );
        taskRepository.deleteTag(task.id(), tag.id());
        assertFalse(taskRepository.taskTagExists(task.id(), tag.id()));

        taskRepository.deleteTag(task.id(), tag.id());
        assertFalse(taskRepository.taskTagExists(task.id(), tag.id()));
    }
}
