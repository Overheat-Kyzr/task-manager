package com.team.task_manager.service.tag;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.team.task_manager.controller.error.exception.tag.TagNotFoundException;
import com.team.task_manager.repository.tag.TagRepository;
import com.team.task_manager.repository.tag.entity.TagDto;
import com.team.task_manager.service.tag.entity.TagScope;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TagServiceTest {
    private final TagRepository repository = mock(TagRepository.class);
    private final TagService service = new TagService(repository);

    // Проверяет получение тегов для назначения от имени текущего пользователя
    @Test
    void returnsAllTags() {
        List<TagDto> tags = List.of(
                new TagDto(
                        1L,
                        "Работа",
                        null
                ),
                new TagDto(
                        2L,
                        "Учёба",
                        7L
                )
        );
        when(repository.findAll(7L)).thenReturn(tags);

        assertEquals(tags, service.findAll(7L, TagScope.ASSIGNABLE));
        verify(repository).findAll(7L);
    }

    // Проверяет получение тегов для фильтрации от имени текущего пользователя
    @Test
    void returnsVisibleTags() {
        List<TagDto> tags = List.of(
                new TagDto(
                        3L,
                        "Совместная работа",
                        8L
                )
        );
        when(repository.findVisible(7L)).thenReturn(tags);

        assertEquals(tags, service.findAll(7L, TagScope.VISIBLE));
        verify(repository).findVisible(7L);
    }

    // Проверяет получение тега по ID
    @Test
    void returnsTagById() {
        TagDto tag = new TagDto(
                1L,
                "Работа",
                7L
        );
        when(repository.findById(1L)).thenReturn(Optional.of(tag));

        assertEquals(tag, service.findById(1L));
    }

    // Проверяет исключение для отсутствующего тега
    @Test
    void rejectsMissingTag() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TagNotFoundException.class, () -> service.findById(1L));
    }
}
