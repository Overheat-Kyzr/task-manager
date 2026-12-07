package com.team.task_manager.controller.tag;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.team.task_manager.repository.tag.entity.TagDto;
import com.team.task_manager.service.tag.TagService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TagControllerTest {
    // Проверяет HTTP-ответ с общим тегом и владельцем личного тега
    @Test
    void returnsAllAvailableTags() throws Exception {
        TagService service = mock(TagService.class);
        when(service.findAll()).thenReturn(
                List.of(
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
                )
        );
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TagController(service))
                .build();

        mockMvc.perform(get("/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Работа"))
                .andExpect(jsonPath("$[0].ownerUserId").hasJsonPath())
                .andExpect(jsonPath("$[0].ownerUserId").value(nullValue()))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Учёба"))
                .andExpect(jsonPath("$[1].ownerUserId").value(7));

        verify(service).findAll();
    }
}
