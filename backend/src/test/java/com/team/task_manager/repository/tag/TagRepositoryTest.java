package com.team.task_manager.repository.tag;

import static com.team.task_manager.jooq.generated.Tables.TAGS;
import static com.team.task_manager.jooq.generated.Tables.TASK_MEMBERS;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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

    // Проверяет, что теги из миграции остаются общими
    @Test
    void returnsDefaultTags() {
        Long userId = createUser();
        assertEquals(
                List.of("Работа", "Учёба", "Личное", "Важное"), tagRepository.findAll(userId)
                        .stream()
                        .map(TagDto::name)
                        .toList()
        );
        assertTrue(
                tagRepository.findAll(userId)
                        .stream()
                        .allMatch(tag -> tag.ownerUserId() == null)
        );
    }

    // Проверяет получение существующего тега по ID
    @Test
    void findsTagById() {
        TagDto tag = tagRepository.findAll(createUser())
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

    // Проверяет чтение владельца личного тега и привязки общих и личных тегов
    @Test
    void addsLoadsAndDeletesTaskTag() {
        Long userId = createUser();
        TaskDto task = createTask(userId);
        taskMemberRepository.add(task.id(), userId, TaskMemberRole.owner);
        TagDto tag = tagRepository.findAll(userId)
                .getFirst();
        TagDto personalTag = createTag(tag.name(), userId);
        Long personalTagId = personalTag.id();

        assertEquals(
                personalTag, tagRepository.findById(personalTagId)
                        .orElseThrow()
        );
        assertTrue(
                tagRepository.findAll(userId)
                        .contains(personalTag)
        );

        taskRepository.addTag(task.id(), tag.id());
        taskRepository.addTag(task.id(), personalTagId);

        assertTrue(taskRepository.taskTagExists(task.id(), tag.id()));
        assertEquals(
                List.of(tag, personalTag), taskRepository.findById(task.id())
                        .orElseThrow()
                        .tags()
        );
        assertEquals(
                List.of(tag, personalTag), taskRepository.findAllByUserId(userId)
                        .getFirst()
                        .tags()
        );
        taskRepository.deleteTag(task.id(), tag.id());
        assertFalse(taskRepository.taskTagExists(task.id(), tag.id()));
        assertTrue(taskRepository.taskTagExists(task.id(), personalTagId));

        taskRepository.deleteTag(task.id(), tag.id());
        assertFalse(taskRepository.taskTagExists(task.id(), tag.id()));
    }

    // Проверяет исключение чужих личных тегов из списка для назначения
    @Test
    void returnsOnlySharedAndOwnTags() {
        Long userId = createUser();
        Long otherUserId = createUser();
        List<TagDto> sharedTags = tagRepository.findAll(userId);
        TagDto ownTag = createTag("Курсач", userId);
        TagDto otherTag = createTag("Курсач", otherUserId);

        List<TagDto> tags = tagRepository.findAll(userId);

        assertEquals(sharedTags.size() + 1, tags.size());
        assertTrue(tags.containsAll(sharedTags));
        assertTrue(tags.contains(ownTag));
        assertFalse(tags.contains(otherTag));
        assertEquals(tags, tagRepository.findVisible(userId));
    }

    // Проверяет видимость без дублей для всех ролей и исчезновение чужого тега
    // после потери доступа
    @ParameterizedTest
    @EnumSource(TaskMemberRole.class)
    void returnsForeignFilterTagsOnlyWhileTasksAreAccessible(
            TaskMemberRole role
    ) {
        Long userId = createUser();
        Long otherUserId = createUser();
        TagDto ownTag = createTag("Личный", userId);
        TagDto visibleTag = createTag("Проект", otherUserId);
        TagDto hiddenTag = createTag("Закрытый проект", otherUserId);
        TaskDto firstTask = createTask(otherUserId);
        TaskDto secondTask = createTask(otherUserId);
        TaskDto hiddenTask = createTask(otherUserId);
        taskMemberRepository.add(firstTask.id(), userId, role);
        taskMemberRepository.add(secondTask.id(), userId, role);
        taskRepository.addTag(firstTask.id(), visibleTag.id());
        taskRepository.addTag(secondTask.id(), visibleTag.id());
        taskRepository.addTag(firstTask.id(), ownTag.id());
        taskRepository.addTag(secondTask.id(), ownTag.id());
        taskRepository.addTag(hiddenTask.id(), hiddenTag.id());
        List<TagDto> assignableTags = tagRepository.findAll(userId);

        List<TagDto> filterTags = tagRepository.findVisible(userId);

        assertEquals(assignableTags.size() + 1, filterTags.size());
        assertTrue(filterTags.containsAll(assignableTags));
        assertTrue(filterTags.contains(visibleTag));
        assertFalse(filterTags.contains(hiddenTag));
        assertFalse(assignableTags.contains(visibleTag));

        taskRepository.deleteTag(firstTask.id(), visibleTag.id());
        assertTrue(
                tagRepository.findVisible(userId)
                        .contains(visibleTag)
        );

        dsl.deleteFrom(TASK_MEMBERS)
                .where(TASK_MEMBERS.TASK_ID.eq(secondTask.id()))
                .and(TASK_MEMBERS.USER_ID.eq(userId))
                .execute();

        assertEquals(assignableTags, tagRepository.findVisible(userId));
    }

    private Long createUser() {
        return dsl.insertInto(USERS)
                .set(USERS.USERNAME, "tag-test-" + UUID.randomUUID())
                .set(USERS.PASSWORD_HASH, "hash")
                .returning(USERS.ID)
                .fetchSingle(USERS.ID);
    }

    private TagDto createTag(
            String name,
            Long ownerUserId
    ) {
        Long tagId = dsl.insertInto(TAGS)
                .set(TAGS.NAME, name)
                .set(TAGS.OWNER_USER_ID, ownerUserId)
                .returning(TAGS.ID)
                .fetchSingle(TAGS.ID);
        return new TagDto(
                tagId,
                name,
                ownerUserId
        );
    }

    private TaskDto createTask(
            Long userId
    ) {
        return taskRepository.create(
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
    }
}
