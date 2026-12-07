package com.team.task_manager.security;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.team.task_manager.config.SecurityConfig;
import com.team.task_manager.controller.auth.AuthController;
import com.team.task_manager.controller.auth.entity.AuthMapper;
import com.team.task_manager.repository.user.entity.UserRole;
import com.team.task_manager.repository.user.UserRepository;
import com.team.task_manager.repository.user.entity.UserDto;
import com.team.task_manager.service.security.DatabaseAuthenticationProvider;
import com.team.task_manager.service.security.auth.AuthService;
import jakarta.servlet.Filter;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class SecurityConfigTest {
    private AnnotationConfigWebApplicationContext context;
    private MockMvc mvc;
    private UserRepository repository;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(TestConfig.class);
        context.refresh();
        repository = context.getBean(UserRepository.class);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        if (context != null) {
            context.close();
        }
    }

    // Проверяет отказ в доступе к административной ручке без входа
    @Test
    void requiresAuthenticationForAdminRequests() throws Exception {
        mvc.perform(get("/admin/probe"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    // Проверяет роль в сессии и запрет административных ручек для USER
    @Test
    void userCanAccessOrdinaryEndpointsButNotAdminEndpoints() throws Exception {
        MockHttpSession session = login(UserRole.USER);

        mvc.perform(get("/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("egor"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/tasks/probe").session(session))
                .andExpect(status().isOk());
        mvc.perform(get("/admin/probe").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));
    }

    // Проверяет доступ администратора с полномочиями из сессии
    @Test
    void adminCanAccessAdminEndpoints() throws Exception {
        MockHttpSession session = login(UserRole.ADMIN);

        mvc.perform(get("/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/admin/probe").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
        mvc.perform(get("/tasks/probe").session(session))
                .andExpect(status().isOk());
    }

    // Проверяет запрет назначения ADMIN при регистрации
    @Test
    void registrationCannotAssignAdminRole() throws Exception {
        when(repository.create(eq("new-user"), anyString())).thenReturn(
                new UserDto(
                        2L,
                        "new-user",
                        "hash",
                        UserRole.USER,
                        null
                )
        );

        mvc.perform(
                post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"new-user","password":"password123","role":"ADMIN"}
                                """)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(repository).create(eq("new-user"), anyString());
    }

    private MockHttpSession login(
            UserRole role
    ) throws Exception {
        PasswordEncoder encoder = context.getBean(PasswordEncoder.class);
        when(repository.findByUsername("egor")).thenReturn(
                Optional.of(
                        new UserDto(
                                1L,
                                "egor",
                                encoder.encode("password123"),
                                role,
                                null
                        )
                )
        );

        return (MockHttpSession) mvc
                .perform(
                        post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"username":"egor","password":"password123"}
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value(role.name()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn()
                .getRequest()
                .getSession(false);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @EnableWebSecurity
    @Import(
        {SecurityConfig.class, AuthController.class, AuthMapper.class, AuthService.class,
                DatabaseAuthenticationProvider.class, ProbeController.class}
    )
    static class TestConfig {
        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        ObjectMapper objectMapper() {
            return JsonMapper.builder()
                    .build();
        }
    }

    @RestController
    static class ProbeController {
        @GetMapping({"/admin/probe", "/tasks/probe"})
        String probe() {
            return "ok";
        }
    }
}
