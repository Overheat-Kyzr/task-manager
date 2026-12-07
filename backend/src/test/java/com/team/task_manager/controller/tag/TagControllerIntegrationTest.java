package com.team.task_manager.controller.tag;

import static com.team.task_manager.jooq.generated.Tables.USERS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.team.task_manager.repository.tag.TagRepository;
import com.team.task_manager.repository.user.UserRepository;
import com.team.task_manager.repository.user.entity.UserDto;
import com.team.task_manager.repository.user.entity.UserRole;
import com.team.task_manager.service.security.entity.AuthenticatedUser;
import jakarta.servlet.Filter;
import java.util.List;
import java.util.UUID;
import org.jooq.DSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Transactional
class TagControllerIntegrationTest {
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository users;
    @Autowired
    private TagRepository tags;
    @Autowired
    private DSLContext dsl;
    @Autowired
    private ObjectMapper mapper;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Проверяет создание личного тега, приватность и конфликт повторного названия
    @ParameterizedTest
    @EnumSource(UserRole.class)
    void createsPrivateTagForCurrentUser(
            UserRole role
    ) throws Exception {
        UserDto user = users.create("tag-creator-" + UUID.randomUUID(), "hash");
        dsl.update(USERS)
                .set(
                        USERS.ROLE,
                        com.team.task_manager.jooq.generated.enums.UserRole.valueOf(role.name())
                )
                .where(USERS.ID.eq(user.id()))
                .execute();
        user = users.findById(user.id())
                .orElseThrow();
        UserDto otherUser = users.create("tag-other-" + UUID.randomUUID(), "hash");
        MockHttpSession userSession = session(user);
        MockHttpSession otherSession = session(otherUser);

        var response = mvc.perform(
                post("/tags").session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Работа  \"}")
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Работа"))
                .andExpect(jsonPath("$.ownerUserId").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.ownerUsername").doesNotHaveJsonPath())
                .andReturn()
                .getResponse();
        long id = mapper.readTree(response.getContentAsString())
                .path("id")
                .asLong();
        assertEquals(
                user.id(), tags.findById(id)
                        .orElseThrow()
                        .ownerUserId()
        );

        mvc.perform(get("/tags").session(userSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(id)).isNotEmpty());
        for (String url : List.of("/tags", "/tags?scope=VISIBLE")) {
            mvc.perform(get(url).session(otherSession))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.id == %d)]".formatted(id)).isEmpty());
        }

        mvc.perform(
                post("/tags").session(userSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" работа \"}")
        )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("TAG_ALREADY_EXISTS"));
        mvc.perform(
                post("/tags").session(otherSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Работа\"}")
        )
                .andExpect(status().isCreated());
    }

    // Проверяет запрет создания тега без входа
    @Test
    void rejectsAnonymousCreation() throws Exception {
        mvc.perform(
                post("/tags").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Личный\"}")
        )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    private MockHttpSession session(
            UserDto user
    ) {
        var principal = new AuthenticatedUser(
                user.id(),
                user.username(),
                user.role()
        );
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + user.role()
                                        .name()
                        )
                )
        );
        var securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext
        );
        return session;
    }
}
