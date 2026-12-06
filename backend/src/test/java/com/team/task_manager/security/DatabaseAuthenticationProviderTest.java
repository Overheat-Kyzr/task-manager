package com.team.task_manager.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.team.task_manager.repository.user.UserRepository;
import com.team.task_manager.repository.user.entity.UserDto;
import com.team.task_manager.service.security.DatabaseAuthenticationProvider;
import com.team.task_manager.service.security.entity.AuthenticatedUser;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class DatabaseAuthenticationProviderTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final DatabaseAuthenticationProvider provider = new DatabaseAuthenticationProvider(
            repository,
            encoder
    );

    @BeforeEach
    void setUp() {
        UserDto user = new UserDto(
                1L,
                "egor",
                encoder.encode("password123"),
                null
        );
        when(repository.findByUsername("egor")).thenReturn(Optional.of(user));
    }

    // Проверяет успешный вход с правильным паролем
    @Test
    void acceptsCorrectPassword() {
        var token = UsernamePasswordAuthenticationToken.unauthenticated("egor", "password123");

        var authentication = provider.authenticate(token);

        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        assertTrue(authentication.isAuthenticated());
        assertEquals(1L, user.id());
        assertEquals("egor", user.username());
    }

    // Проверяет отказ при неверном пароле
    @Test
    void rejectsIncorrectPassword() {
        var token = UsernamePasswordAuthenticationToken.unauthenticated("egor", "incorrect");

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(token));
    }

    // Проверяет отказ при неизвестном пользователе
    @Test
    void rejectsUnknownUser() {
        var token = UsernamePasswordAuthenticationToken.unauthenticated("unknown", "password123");

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(token));
    }
}
